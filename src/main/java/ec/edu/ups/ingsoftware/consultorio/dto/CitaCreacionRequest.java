package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

@Schema(description = "Datos para agendar una nueva cita médica en un bloque libre")
public record CitaCreacionRequest(
        @NotNull(message = "El identificador del paciente es obligatorio")
        @Schema(description = "Identificador del paciente", example = "1")
        Long idPaciente,

        @NotNull(message = "El identificador del médico es obligatorio")
        @Schema(description = "Identificador del médico", example = "1")
        Long idMedico,

        @NotNull(message = "La fecha de la cita es obligatoria")
        @Schema(description = "Fecha de atención (AAAA-MM-DD)", example = "2026-12-21")
        LocalDate fecha,

        @NotNull(message = "La hora de inicio del bloque es obligatoria")
        @Schema(description = "Hora de inicio del bloque autorizado (HH:mm)", example = "08:00")
        LocalTime horaInicio,

        @NotBlank(message = "El motivo de consulta es obligatorio")
        @Size(max = 250, message = "El motivo de consulta no puede superar 250 caracteres")
        @Schema(description = "Motivo breve de la consulta", example = "Control general preventivo")
        String motivoConsulta
) {
}
