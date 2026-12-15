package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

@Schema(description = "Solicitud para reprogramar una cita hacia un nuevo bloque disponible")
public record CitaReprogramarRequest(
        @NotNull(message = "La nueva fecha es obligatoria")
        @Schema(description = "Nueva fecha solicitada (AAAA-MM-DD)", example = "2026-12-22")
        LocalDate nuevaFecha,

        @NotNull(message = "La nueva hora de inicio es obligatoria")
        @Schema(description = "Nueva hora de inicio del bloque (HH:mm)", example = "10:00")
        LocalTime nuevaHoraInicio,

        @NotBlank(message = "El motivo de reprogramación es obligatorio")
        @Size(max = 250, message = "El motivo no puede superar 250 caracteres")
        @Schema(description = "Motivo de la reprogramación", example = "Solicitud del paciente por horario laboral")
        String motivo
) {
}
