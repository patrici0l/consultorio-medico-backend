package ec.edu.ups.ingsoftware.consultorio.dto;

import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Schema(description = "Resultado de búsqueda filtrada de agenda con conteo exacto (RF-09)")
public record AgendaFiltradaResponse(
        @Schema(description = "Fecha aplicada como filtro (null si no se filtró por fecha)")
        LocalDate fechaFiltro,

        @Schema(description = "Identificador del médico aplicado como filtro (null si no se filtró por médico)")
        Long idMedicoFiltro,

        @Schema(description = "Estado de cita aplicado como filtro (null si no se filtró por estado)")
        EstadoCita estadoFiltro,

        @Schema(description = "Total exacto de citas coincidentes con los filtros")
        int totalResultados,

        @Schema(description = "Listado de citas encontradas ordenado por fecha y hora de inicio")
        List<CitaResponse> citas
) {
    public AgendaFiltradaResponse {
        citas = citas == null ? Collections.emptyList() : List.copyOf(citas);
    }
}
