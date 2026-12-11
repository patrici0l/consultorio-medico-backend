package ec.edu.ups.ingsoftware.consultorio.dto;

import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Proyección segura de cuenta de usuario (omite passwordHash según RNF-03)")
public record UsuarioResponse(
        @Schema(description = "Identificador único del usuario", example = "1")
        Long idUsuario,

        @Schema(description = "Nombre de usuario", example = "dr.fernandez")
        String nombreUsuario,

        @Schema(description = "Nombre completo", example = "Dr. Juan Carlos Fernández")
        String nombreCompleto,

        @Schema(description = "Correo electrónico", example = "jfernandez@consultorio-ups.edu.ec")
        String correo,

        @Schema(description = "Rol asignado", example = "MEDICO")
        RolUsuario rol,

        @Schema(description = "Indica si la cuenta está habilitada", example = "true")
        boolean activo,

        @Schema(description = "Fecha y hora de creación de la cuenta")
        LocalDateTime fechaCreacion
) {
}
