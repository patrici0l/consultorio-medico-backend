package ec.edu.ups.ingsoftware.consultorio.dto;

import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar una cuenta de usuario interna")
public record UsuarioRegistroRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(min = 3, max = 60, message = "El nombre de usuario debe tener entre 3 y 60 caracteres")
        @Schema(description = "Nombre de usuario único", example = "dr.fernandez")
        String nombreUsuario,

        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 120, message = "El nombre completo no puede superar 120 caracteres")
        @Schema(description = "Nombre completo", example = "Dr. Juan Carlos Fernández")
        String nombreCompleto,

        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "El correo electrónico no tiene un formato válido")
        @Size(max = 120, message = "El correo no puede superar 120 caracteres")
        @Schema(description = "Correo electrónico institucional", example = "jfernandez@consultorio-ups.edu.ec")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 100, message = "La contraseña debe tener al menos 6 caracteres")
        @Schema(description = "Contraseña inicial en texto plano (se almacenará cifrada con BCrypt)", example = "Doctor2026*")
        String clave,

        @NotNull(message = "El rol del usuario es obligatorio")
        @Schema(description = "Rol asignado", example = "MEDICO")
        RolUsuario rol
) {
}
