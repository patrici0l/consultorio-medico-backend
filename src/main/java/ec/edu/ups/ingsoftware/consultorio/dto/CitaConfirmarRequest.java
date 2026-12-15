package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Solicitud para confirmar una cita pendiente")
public record CitaConfirmarRequest(
        @NotBlank(message = "El motivo de confirmación es obligatorio")
        @Size(max = 250, message = "El motivo no puede superar 250 caracteres")
        @Schema(description = "Motivo o medio de confirmación", example = "Confirmada por llamada con el paciente")
        String motivo
) {
}
