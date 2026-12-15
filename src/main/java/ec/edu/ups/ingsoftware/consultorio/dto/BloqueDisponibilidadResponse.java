package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalTime;

@Schema(description = "Estado de disponibilidad de un bloque horario específico")
public record BloqueDisponibilidadResponse(
        @Schema(description = "Hora de inicio del bloque", example = "08:00")
        LocalTime horaInicio,

        @Schema(description = "Hora de fin del bloque", example = "08:30")
        LocalTime horaFin,

        @Schema(description = "Indica si el bloque está libre para agendar", example = "true")
        boolean disponible,

        @Schema(description = "Etiqueta visual de ocupación", example = "LIBRE")
        String estadoOcupacion
) {
}
