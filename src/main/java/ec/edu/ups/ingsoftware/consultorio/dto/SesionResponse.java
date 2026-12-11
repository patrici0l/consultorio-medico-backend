package ec.edu.ups.ingsoftware.consultorio.dto;

import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Información de la sesión autenticada y módulos habilitados por rol")
public record SesionResponse(
        @Schema(description = "Token de sesión para enviar en el encabezado X-Session-Token")
        String token,

        @Schema(description = "Identificador del usuario autenticado", example = "1")
        Long idUsuario,

        @Schema(description = "Nombre de usuario", example = "admin")
        String nombreUsuario,

        @Schema(description = "Nombre completo del usuario", example = "Administrador General")
        String nombreCompleto,

        @Schema(description = "Rol asignado", example = "ADMINISTRADOR")
        RolUsuario rol,

        @Schema(description = "Lista de módulos habilitados para el rol")
        List<String> modulosAutorizados,

        @Schema(description = "Fecha y hora estimada de expiración por inactividad")
        LocalDateTime expiraEn
) {
}
