package ec.edu.ups.ingsoftware.consultorio.dto;

import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Registro de cierre clínico de la cita por parte del médico asignado")
public record CitaAtencionRequest(
        @NotNull(message = "El estado final de atención es obligatorio")
        @Schema(description = "Estado final permitido: ATENDIDA o NO_ASISTIO", example = "ATENDIDA")
        EstadoCita estadoFinal,

        @NotBlank(message = "La observación breve de la atención es obligatoria")
        @Size(max = 400, message = "La observación no puede superar 400 caracteres")
        @Schema(description = "Observación breve de la atención o inasistencia", example = "Paciente atendido sin novedades; se indicó control en 30 días")
        String observacion
) {
}
