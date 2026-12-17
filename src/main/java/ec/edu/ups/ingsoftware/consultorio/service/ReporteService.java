package ec.edu.ups.ingsoftware.consultorio.service;

import ec.edu.ups.ingsoftware.consultorio.dto.ReporteCitasResponse;
import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import java.time.LocalDate;

public interface ReporteService {

    ReporteCitasResponse generarReporteCitas(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Long idMedico,
            EstadoCita estado
    );
}
