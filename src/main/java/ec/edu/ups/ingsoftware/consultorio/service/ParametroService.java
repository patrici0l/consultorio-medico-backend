package ec.edu.ups.ingsoftware.consultorio.service;

import ec.edu.ups.ingsoftware.consultorio.dto.ParametroActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.ParametroResponse;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ParametroService {

    String CLAVE_DURACION_BLOQUE_MIN = "DURACION_BLOQUE_MIN";
    String CLAVE_ANTICIPACION_CANCELACION_HRS = "ANTICIPACION_MIN_CANCELACION_HRS";
    String CLAVE_TIMEOUT_SESION_MIN = "TIMEOUT_SESION_MIN";
    String CLAVE_ESTADOS_RECORDATORIO = "ESTADOS_RECORDATORIO_DIA_SIGUIENTE";
    String CLAVE_PERMITIR_CIERRE_PENDIENTE = "PERMITIR_CIERRE_DESDE_PENDIENTE";

    List<ParametroResponse> listarParametros();

    ParametroResponse consultarParametro(String clave);

    String obtenerValorTexto(String clave, String valorPorDefecto);

    int obtenerValorEntero(String clave, int valorPorDefecto);

    boolean obtenerValorBooleano(String clave, boolean valorPorDefecto);

    ParametroResponse actualizarParametro(String clave, ParametroActualizacionRequest request, Long idUsuarioActualiza);

    void validarAnticipacion(LocalDate fechaCita, LocalTime horaInicioCita);
}
