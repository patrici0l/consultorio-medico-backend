package ec.edu.ups.ingsoftware.consultorio.service.impl;

import ec.edu.ups.ingsoftware.consultorio.dto.ParametroActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.ParametroResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.exception.ResourceNotFoundException;
import ec.edu.ups.ingsoftware.consultorio.model.ParametroSistema;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.model.repository.ParametroSistemaRepository;
import ec.edu.ups.ingsoftware.consultorio.service.ParametroService;
import ec.edu.ups.ingsoftware.consultorio.service.UsuarioService;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ParametroServiceImpl implements ParametroService {

    private final ParametroSistemaRepository parametroRepository;
    private final UsuarioService usuarioService;
    private final Clock clock;

    public ParametroServiceImpl(
            ParametroSistemaRepository parametroRepository,
            UsuarioService usuarioService,
            Clock clock
    ) {
        this.parametroRepository = parametroRepository;
        this.usuarioService = usuarioService;
        this.clock = clock;
    }

    @Override
    public List<ParametroResponse> listarParametros() {
        return parametroRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ParametroResponse consultarParametro(String clave) {
        ParametroSistema parametro = parametroRepository.findById(clave)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Parámetro del sistema no encontrado: " + clave,
                        "clave"));
        return toResponse(parametro);
    }

    @Override
    public String obtenerValorTexto(String clave, String valorPorDefecto) {
        return parametroRepository.findById(clave)
                .map(ParametroSistema::getValorParametro)
                .filter(v -> !v.isBlank())
                .orElse(valorPorDefecto);
    }

    @Override
    public int obtenerValorEntero(String clave, int valorPorDefecto) {
        String valor = obtenerValorTexto(clave, String.valueOf(valorPorDefecto));
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException ex) {
            return valorPorDefecto;
        }
    }

    @Override
    public boolean obtenerValorBooleano(String clave, boolean valorPorDefecto) {
        return parametroRepository.findById(clave)
                .map(ParametroSistema::getValorParametro)
                .map(String::trim)
                .map(Boolean::parseBoolean)
                .orElse(valorPorDefecto);
    }

    @Override
    @Transactional
    public ParametroResponse actualizarParametro(
            String clave,
            ParametroActualizacionRequest request,
            Long idUsuarioActualiza
    ) {
        ParametroSistema parametro = parametroRepository.findById(clave)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Parámetro del sistema no encontrado: " + clave,
                        "clave"));

        String valorNormalizado = validarValorPorClave(clave, request.valorParametro());
        parametro.setValorParametro(valorNormalizado);
        if (idUsuarioActualiza != null) {
            Usuario usuario = usuarioService.obtenerEntidadPorId(idUsuarioActualiza);
            parametro.setUsuarioActualiza(usuario);
        }
        parametro.setFechaActualizacion(LocalDateTime.now(clock));

        return toResponse(parametroRepository.save(parametro));
    }

    @Override
    public void validarAnticipacion(LocalDate fechaCita, LocalTime horaInicioCita) {
        if (fechaCita == null || horaInicioCita == null) {
            throw new BusinessRuleException("La fecha y hora de la cita son obligatorias para validar anticipación", "fecha");
        }
        int horasMinimas = Math.max(0, obtenerValorEntero(CLAVE_ANTICIPACION_CANCELACION_HRS, 2));
        LocalDateTime instanteCita = LocalDateTime.of(fechaCita, horaInicioCita);
        LocalDateTime limiteMinimo = LocalDateTime.now(clock).plusHours(horasMinimas);

        if (instanteCita.isBefore(limiteMinimo)) {
            throw new BusinessRuleException(
                    "La operación incumple la anticipación mínima configurada de " + horasMinimas + " horas.",
                    "fecha");
        }
    }

    private String validarValorPorClave(String clave, String valorBruto) {
        String valor = valorBruto == null ? "" : valorBruto.trim();
        if (valor.isEmpty()) {
            throw new BusinessRuleException("El valor del parámetro no puede estar vacío", "valorParametro");
        }

        return switch (clave) {
            case CLAVE_DURACION_BLOQUE_MIN, CLAVE_TIMEOUT_SESION_MIN -> {
                int numero = parsearEntero(valor);
                if (numero <= 0) {
                    throw new BusinessRuleException(
                            "El parámetro " + clave + " debe ser un número entero mayor a 0",
                            "valorParametro");
                }
                yield String.valueOf(numero);
            }
            case CLAVE_ANTICIPACION_CANCELACION_HRS -> {
                int horas = parsearEntero(valor);
                if (horas < 0) {
                    throw new BusinessRuleException(
                            "El parámetro " + clave + " debe ser un número entero mayor o igual a 0",
                            "valorParametro");
                }
                yield String.valueOf(horas);
            }
            case CLAVE_PERMITIR_CIERRE_PENDIENTE -> {
                if (!"true".equalsIgnoreCase(valor) && !"false".equalsIgnoreCase(valor)) {
                    throw new BusinessRuleException(
                            "El parámetro " + clave + " solo acepta valores 'true' o 'false'",
                            "valorParametro");
                }
                yield valor.toLowerCase();
            }
            default -> valor;
        };
    }

    private int parsearEntero(String valor) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException ex) {
            throw new BusinessRuleException(
                    "El valor '" + valor + "' no es un número entero válido",
                    "valorParametro");
        }
    }

    private ParametroResponse toResponse(ParametroSistema parametro) {
        String actualizadoPor = parametro.getUsuarioActualiza() != null
                ? parametro.getUsuarioActualiza().getNombreUsuario()
                : "sistema";
        return new ParametroResponse(
                parametro.getClaveParametro(),
                parametro.getValorParametro(),
                parametro.getDescripcion(),
                actualizadoPor,
                parametro.getFechaActualizacion()
        );
    }
}
