package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar un médico en el consultorio")
public record MedicoRegistroRequest(
        @Schema(description = "Identificador opcional del usuario con rol MEDICO vinculado (relación 1:0..1)", example = "3")
        Long idUsuario,

        @NotBlank(message = "El código de registro profesional es obligatorio")
        @Size(max = 40, message = "El código de registro no puede superar 40 caracteres")
        @Schema(description = "Código único de registro profesional", example = "MSP-2026-002")
        String codigoRegistro,

        @NotBlank(message = "Los nombres completos del médico son obligatorios")
        @Size(max = 140, message = "Los nombres completos no pueden superar 140 caracteres")
        @Schema(description = "Nombres y apellidos del médico", example = "Dra. Sofía Andrade Vega")
        String nombresCompletos,

        @NotBlank(message = "La especialidad médica es obligatoria")
        @Size(max = 90, message = "La especialidad no puede superar 90 caracteres")
        @Schema(description = "Especialidad médica", example = "Pediatría")
        String especialidad
) {
}
