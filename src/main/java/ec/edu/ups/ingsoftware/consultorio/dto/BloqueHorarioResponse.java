package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalTime;

@Schema(description = "Bloque de atención autorizado derivado de un horario médico")
public record BloqueHorarioResponse(
        @Schema(description = "Hora de inicio del bloque", example = "08:00")
        LocalTime horaInicio,

        @Schema(description = "Hora de fin del bloque", example = "08:30")
        LocalTime horaFin
) {
}
