package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Registro histórico inmutable de eventos y consultas en la bitácora")
public record BitacoraResponse(
        @Schema(description = "Identificador único del registro en bitácora", example = "1")
        Long idBitacora,

        @Schema(description = "Identificador de la cita asociada (si aplica)", example = "10")
        Long idCita,

        @Schema(description = "Usuario responsable del evento", example = "recepcion")
        String nombreUsuario,

        @Schema(description = "Rol del usuario que ejecutó la acción", example = "RECEPCIONISTA")
        String rolUsuario,

        @Schema(description = "Tipo de acción auditada", example = "CREACION")
        String accion,

        @Schema(description = "Estado previo de la cita", example = "PENDIENTE")
        String estadoAnterior,

        @Schema(description = "Nuevo estado de la cita", example = "CONFIRMADA")
        String estadoNuevo,

        @Schema(description = "Motivo o detalle registrado del evento")
        String detalleMotivo,

        @Schema(description = "Fecha y hora exacta del evento")
        LocalDateTime fechaEvento
) {
}
