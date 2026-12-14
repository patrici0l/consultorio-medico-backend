package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Schema(description = "Datos para modificar un bloque horario existente del médico")
public record HorarioActualizacionRequest(
        @NotNull(message = "El día de la semana es obligatorio")
        @Schema(description = "Día de la semana", example = "MONDAY")
        DayOfWeek diaSemana,

        @NotNull(message = "La hora de inicio es obligatoria")
        @Schema(description = "Hora de inicio (HH:mm)", example = "08:00")
        LocalTime horaInicio,

        @NotNull(message = "La hora de fin es obligatoria")
        @Schema(description = "Hora de fin (HH:mm)", example = "11:00")
        LocalTime horaFin,

        @NotNull(message = "La duración del bloque en minutos es obligatoria")
        @Positive(message = "La duración del bloque en minutos debe ser mayor a cero")
        @Schema(description = "Duración de cada bloque en minutos", example = "30")
        Integer duracionBloqueMin,

        @NotNull(message = "El estado activo es obligatorio")
        @Schema(description = "Indica si el bloque horario permanece activo", example = "true")
        Boolean activo
) {
}
