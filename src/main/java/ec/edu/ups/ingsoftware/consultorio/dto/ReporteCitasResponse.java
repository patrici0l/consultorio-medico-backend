package ec.edu.ups.ingsoftware.consultorio.dto;

import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Schema(description = "Reporte consolidado de citas por período, médico y estado (RF-11)")
public record ReporteCitasResponse(
        @Schema(description = "Fecha inicial del período reportado")
        LocalDate fechaInicio,

        @Schema(description = "Fecha final del período reportado")
        LocalDate fechaFin,

        @Schema(description = "Identificador del médico filtrado (null si incluye todos)")
        Long idMedicoFiltro,

        @Schema(description = "Estado filtrado (null si incluye todos los estados)")
        EstadoCita estadoFiltro,

        @Schema(description = "Total global de citas en el reporte")
        long totalCitas,

        @Schema(description = "Total de citas en estado PENDIENTE")
        long totalPendientes,

        @Schema(description = "Total de citas en estado CONFIRMADA")
        long totalConfirmadas,

        @Schema(description = "Total de citas en estado ATENDIDA")
        long totalAtendidas,

        @Schema(description = "Total de citas en estado CANCELADA")
        long totalCanceladas,

        @Schema(description = "Total de citas en estado NO_ASISTIO")
        long totalNoAsistio,

        @Schema(description = "Totales desglosados por médico")
        List<ResumenMedicoReporteResponse> resumenPorMedico,

        @Schema(description = "Detalle de citas incluidas en el reporte")
        List<CitaResponse> detalleCitas
) {
    public ReporteCitasResponse {
        resumenPorMedico = resumenPorMedico == null ? Collections.emptyList() : List.copyOf(resumenPorMedico);
        detalleCitas = detalleCitas == null ? Collections.emptyList() : List.copyOf(detalleCitas);
    }
}
