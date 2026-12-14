package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información del médico registrado")
public record MedicoResponse(
        @Schema(description = "Identificador único del médico", example = "1")
        Long idMedico,

        @Schema(description = "Identificador del usuario vinculado si posee cuenta interna", example = "3")
        Long idUsuario,

        @Schema(description = "Nombre de usuario vinculado", example = "dr.ortiz")
        String nombreUsuario,

        @Schema(description = "Código profesional único", example = "MSP-001")
        String codigoRegistro,

        @Schema(description = "Nombres completos del médico", example = "Dr. Mauricio Ortiz")
        String nombresCompletos,

        @Schema(description = "Especialidad", example = "Medicina General")
        String especialidad,

        @Schema(description = "Indica si el médico se encuentra activo", example = "true")
        boolean activo
) {
}
