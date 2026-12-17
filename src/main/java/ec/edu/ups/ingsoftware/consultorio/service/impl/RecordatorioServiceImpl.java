package ec.edu.ups.ingsoftware.consultorio.service.impl;

import ec.edu.ups.ingsoftware.consultorio.dto.RecordatorioResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.exception.ResourceNotFoundException;
import ec.edu.ups.ingsoftware.consultorio.model.Cita;
import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import ec.edu.ups.ingsoftware.consultorio.model.RecordatorioInterno;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.model.repository.CitaRepository;
import ec.edu.ups.ingsoftware.consultorio.model.repository.RecordatorioInternoRepository;
import ec.edu.ups.ingsoftware.consultorio.service.AuditoriaService;
import ec.edu.ups.ingsoftware.consultorio.service.ParametroService;
import ec.edu.ups.ingsoftware.consultorio.service.RecordatorioService;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RecordatorioServiceImpl implements RecordatorioService {

    private final RecordatorioInternoRepository recordatorioRepository;
    private final CitaRepository citaRepository;
    private final ParametroService parametroService;
    private final AuditoriaService auditoriaService;
    private final Clock clock;

    public RecordatorioServiceImpl(
            RecordatorioInternoRepository recordatorioRepository,
            CitaRepository citaRepository,
            ParametroService parametroService,
            AuditoriaService auditoriaService,
            Clock clock
    ) {
        this.recordatorioRepository = recordatorioRepository;
        this.citaRepository = citaRepository;
        this.parametroService = parametroService;
        this.auditoriaService = auditoriaService;
        this.clock = clock;
    }

    @Override
    @Transactional
    public List<RecordatorioResponse> listarRecordatoriosDiaSiguiente(LocalDate fechaObjetivo) {
        LocalDate objetivo = fechaObjetivo != null ? fechaObjetivo : LocalDate.now(clock).plusDays(1);
        List<EstadoCita> estadosConfigurados = obtenerEstadosConfigurados();

        List<Cita> citasObjetivo = citaRepository.findByFechaAndEstadoInOrderByHoraInicioAsc(objetivo, estadosConfigurados);
        for (Cita cita : citasObjetivo) {
            if (recordatorioRepository.findByCitaIdCita(cita.getIdCita()).isEmpty()) {
                String mensaje = construirMensaje(cita);
                recordatorioRepository.save(new RecordatorioInterno(cita, objetivo, mensaje));
            }
        }

        return recordatorioRepository.findActivosPorFechaObjetivo(objetivo)
                .stream()
                .filter(r -> estadosConfigurados.contains(r.getCita().getEstado()))
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public RecordatorioResponse marcarComoRevisado(Long idRecordatorio, Usuario usuarioRevisa) {
        RecordatorioInterno recordatorio = recordatorioRepository.findById(idRecordatorio)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Recordatorio interno no encontrado con id: " + idRecordatorio,
                        "idRecordatorio"));

        if (!recordatorio.isActivo()) {
            throw new BusinessRuleException(
                    "No se puede marcar como revisado un recordatorio inactivo",
                    "idRecordatorio");
        }

        recordatorio.marcarRevisado(usuarioRevisa, LocalDateTime.now(clock));
        RecordatorioInterno guardado = recordatorioRepository.save(recordatorio);

        Cita cita = guardado.getCita();
        auditoriaService.registrarEvento(
                cita.getIdCita(),
                usuarioRevisa,
                "REVISION_RECORDATORIO",
                cita.getEstado(),
                cita.getEstado(),
                "Recordatorio interno revisado para la cita del " + cita.getFecha() + " " + cita.getHoraInicio()
        );

        return toResponse(guardado);
    }

    private List<EstadoCita> obtenerEstadosConfigurados() {
        String valor = parametroService.obtenerValorTexto(
                ParametroService.CLAVE_ESTADOS_RECORDATORIO,
                "CONFIRMADA,PENDIENTE"
        );
        Set<EstadoCita> estados = new LinkedHashSet<>();
        for (String parte : valor.split(",")) {
            String token = parte.trim().toUpperCase(Locale.ROOT);
            if (token.isEmpty()) {
                continue;
            }
            try {
                estados.add(EstadoCita.valueOf(token));
            } catch (IllegalArgumentException ignored) {
                // Ignorar valores malformados heredados y aplicar respaldo si queda vacío
            }
        }
        if (estados.isEmpty()) {
            return List.of(EstadoCita.CONFIRMADA, EstadoCita.PENDIENTE);
        }
        return new ArrayList<>(estados);
    }

    private String construirMensaje(Cita cita) {
        return "Recordatorio de cita para " + cita.getPaciente().getNombresCompletos()
                + " con " + cita.getMedico().getNombresCompletos()
                + " a las " + cita.getHoraInicio();
    }

    private RecordatorioResponse toResponse(RecordatorioInterno recordatorio) {
        Cita cita = recordatorio.getCita();
        String usuarioRevisa = recordatorio.getUsuarioRevisa() != null
                ? recordatorio.getUsuarioRevisa().getNombreUsuario()
                : null;
        return new RecordatorioResponse(
                recordatorio.getIdRecordatorio(),
                cita.getIdCita(),
                recordatorio.getFechaCitaObjetivo(),
                cita.getHoraInicio(),
                cita.getHoraFin(),
                cita.getEstado(),
                cita.getPaciente().getCedula(),
                cita.getPaciente().getNombresCompletos(),
                cita.getMedico().getNombresCompletos(),
                cita.getMedico().getEspecialidad(),
                recordatorio.getMensaje(),
                recordatorio.isRevisado(),
                recordatorio.isActivo(),
                usuarioRevisa,
                recordatorio.getFechaRevision()
        );
    }
}
