package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Totales de citas agrupados por médico en un reporte (RF-11)")
public record ResumenMedicoReporteResponse(
        @Schema(description = "Identificador del médico", example = "1")
        Long idMedico,

        @Schema(description = "Nombre completo del médico", example = "Dr. Mauricio Ortiz")
        String nombreMedico,

        @Schema(description = "Especialidad del médico", example = "Medicina General")
        String especialidad,

        @Schema(description = "Total de citas del médico en el período", example = "5")
        long totalCitas,

        @Schema(description = "Total en estado PENDIENTE", example = "1")
        long pendientes,

        @Schema(description = "Total en estado CONFIRMADA", example = "1")
        long confirmadas,

        @Schema(description = "Total en estado ATENDIDA", example = "2")
        long atendidas,

        @Schema(description = "Total en estado CANCELADA", example = "1")
        long canceladas,

        @Schema(description = "Total en estado NO_ASISTIO", example = "0")
        long noAsistio
) {
}
