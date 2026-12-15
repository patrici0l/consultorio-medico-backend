package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "Disponibilidad diaria de bloques libres y ocupados de un médico")
public record DisponibilidadResponse(
        @Schema(description = "Identificador del médico", example = "1")
        Long idMedico,

        @Schema(description = "Nombres del médico", example = "Dr. Mauricio Ortiz")
        String nombreMedico,

        @Schema(description = "Especialidad médica", example = "Medicina General")
        String especialidad,

        @Schema(description = "Fecha consultada (AAAA-MM-DD)", example = "2026-12-21")
        LocalDate fecha,

        @Schema(description = "Total de bloques libres")
        int totalLibres,

        @Schema(description = "Total de bloques ocupados")
        int totalOcupados,

        @Schema(description = "Listado ordenado de bloques horarios del día")
        List<BloqueDisponibilidadResponse> bloques
) {
}
