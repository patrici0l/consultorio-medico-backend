package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Schema(description = "Detalle del bloque horario configurado para un médico")
public record HorarioResponse(
        @Schema(description = "Identificador del horario", example = "1")
        Long idHorario,

        @Schema(description = "Identificador del médico", example = "1")
        Long idMedico,

        @Schema(description = "Día de la semana", example = "MONDAY")
        DayOfWeek diaSemana,

        @Schema(description = "Hora de inicio", example = "08:00")
        LocalTime horaInicio,

        @Schema(description = "Hora de fin", example = "12:00")
        LocalTime horaFin,

        @Schema(description = "Duración de bloque en minutos", example = "30")
        Integer duracionBloqueMin,

        @Schema(description = "Estado activo del horario", example = "true")
        boolean activo
) {
}
