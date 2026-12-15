package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Solicitud para cancelar lógicamente una cita conservando su historial")
public record CitaCancelarRequest(
        @NotBlank(message = "El motivo de cancelación es obligatorio")
        @Size(max = 250, message = "El motivo no puede superar 250 caracteres")
        @Schema(description = "Motivo de cancelación", example = "Paciente no podrá asistir por viaje")
        String motivo
) {
}
