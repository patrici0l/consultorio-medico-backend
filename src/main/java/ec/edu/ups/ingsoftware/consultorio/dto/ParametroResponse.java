package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Parámetro operativo del consultorio médico")
public record ParametroResponse(
        @Schema(description = "Clave única del parámetro", example = "DURACION_BLOQUE_MIN")
        String claveParametro,

        @Schema(description = "Valor vigente del parámetro", example = "30")
        String valorParametro,

        @Schema(description = "Descripción funcional del parámetro")
        String descripcion,

        @Schema(description = "Nombre de usuario del último administrador que lo actualizó", example = "admin")
        String actualizadoPor,

        @Schema(description = "Fecha y hora de última actualización")
        LocalDateTime fechaActualizacion
) {
}
