package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciales de inicio de sesión")
public record LoginRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Schema(description = "Nombre de usuario único", example = "admin")
        String nombreUsuario,

        @NotBlank(message = "La contraseña es obligatoria")
        @Schema(description = "Contraseña de acceso", example = "Admin2026*")
        String clave
) {
}
