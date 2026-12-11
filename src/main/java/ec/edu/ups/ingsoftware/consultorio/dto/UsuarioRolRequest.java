package ec.edu.ups.ingsoftware.consultorio.dto;

import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Solicitud para reasignar el rol de un usuario")
public record UsuarioRolRequest(
        @NotNull(message = "El rol es obligatorio")
        @Schema(description = "Nuevo rol a asignar", example = "RECEPCIONISTA")
        RolUsuario rol
) {
}
