package ec.edu.ups.ingsoftware.consultorio.service.impl;

import ec.edu.ups.ingsoftware.consultorio.dto.BitacoraResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import ec.edu.ups.ingsoftware.consultorio.model.RegistroBitacora;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.model.repository.RegistroBitacoraRepository;
import ec.edu.ups.ingsoftware.consultorio.service.AuditoriaService;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuditoriaServiceImpl implements AuditoriaService {

    private final RegistroBitacoraRepository bitacoraRepository;
    private final Clock clock;

    public AuditoriaServiceImpl(RegistroBitacoraRepository bitacoraRepository, Clock clock) {
        this.bitacoraRepository = bitacoraRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public RegistroBitacora registrarEvento(
            Long idCita,
            Usuario usuario,
            String accion,
            EstadoCita estadoAnterior,
            EstadoCita estadoNuevo,
            String detalleMotivo
    ) {
        if (usuario == null) {
            throw new BusinessRuleException("El usuario responsable es obligatorio para registrar bitácora", "usuario");
        }
        String accionLimpia = normalizarTexto(accion, "La acción de auditoría es obligatoria", "accion");
        String motivoLimpio = normalizarTexto(detalleMotivo, "El motivo del registro en bitácora es obligatorio", "detalleMotivo");

        RegistroBitacora registro = new RegistroBitacora(
                idCita,
                usuario,
                accionLimpia,
                estadoAnterior != null ? estadoAnterior.name() : null,
                estadoNuevo != null ? estadoNuevo.name() : null,
                motivoLimpio,
                LocalDateTime.now(clock)
        );
        return bitacoraRepository.save(registro);
    }

    @Override
    @Transactional
    public RegistroBitacora registrarConsulta(
            Usuario usuario,
            String cedulaConsultada,
            Long idCitaReferencia,
            int totalResultados
    ) {
        String cedula = normalizarTexto(cedulaConsultada, "La cédula consultada es obligatoria", "cedula");
        String detalle = "Consulta de citas por cédula " + cedula
                + " (resultados: " + totalResultados + ")";
        return registrarEvento(
                idCitaReferencia,
                usuario,
                "CONSULTA_CEDULA",
                null,
                null,
                detalle
        );
    }

    @Override
    public List<BitacoraResponse> listarHistorialCita(Long idCita) {
        return bitacoraRepository.findByIdCitaOrderByFechaEventoAsc(idCita)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<BitacoraResponse> listarBitacoraGeneral() {
        return bitacoraRepository.findAllByOrderByFechaEventoDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private String normalizarTexto(String texto, String mensajeError, String campo) {
        String limpio = texto == null ? "" : texto.trim();
        if (limpio.isEmpty()) {
            throw new BusinessRuleException(mensajeError, campo);
        }
        return limpio;
    }

    private BitacoraResponse toResponse(RegistroBitacora registro) {
        return new BitacoraResponse(
                registro.getIdBitacora(),
                registro.getIdCita(),
                registro.getUsuario().getNombreUsuario(),
                registro.getUsuario().getRol().name(),
                registro.getAccion(),
                registro.getEstadoAnterior(),
                registro.getEstadoNuevo(),
                registro.getDetalleMotivo(),
                registro.getFechaEvento()
        );
    }
}
