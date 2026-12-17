package ec.edu.ups.ingsoftware.consultorio.service.impl;

import ec.edu.ups.ingsoftware.consultorio.dto.CitaResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.ReporteCitasResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.ResumenMedicoReporteResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.model.Cita;
import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import ec.edu.ups.ingsoftware.consultorio.model.Medico;
import ec.edu.ups.ingsoftware.consultorio.model.repository.CitaRepository;
import ec.edu.ups.ingsoftware.consultorio.service.AgendaService;
import ec.edu.ups.ingsoftware.consultorio.service.ReporteService;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReporteServiceImpl implements ReporteService {

    private final CitaRepository citaRepository;
    private final AgendaService agendaService;

    public ReporteServiceImpl(CitaRepository citaRepository, AgendaService agendaService) {
        this.citaRepository = citaRepository;
        this.agendaService = agendaService;
    }

    @Override
    public ReporteCitasResponse generarReporteCitas(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Long idMedico,
            EstadoCita estado
    ) {
        if (fechaInicio == null) {
            throw new BusinessRuleException("La fecha de inicio del reporte es obligatoria", "fechaInicio");
        }
        if (fechaFin == null) {
            throw new BusinessRuleException("La fecha de fin del reporte es obligatoria", "fechaFin");
        }
        if (fechaFin.isBefore(fechaInicio)) {
            throw new BusinessRuleException(
                    "La fecha de fin del reporte no puede ser anterior a la fecha de inicio",
                    "fechaFin");
        }
        if (idMedico != null) {
            agendaService.obtenerEntidadMedicoPorId(idMedico);
        }

        List<Cita> citas = citaRepository.buscarParaReporte(fechaInicio, fechaFin, idMedico, estado);

        Map<EstadoCita, Long> totalesGlobales = inicializarContadores();
        Map<Long, AcumuladorMedico> acumuladoresPorMedico = new LinkedHashMap<>();

        for (Cita cita : citas) {
            EstadoCita estadoCita = cita.getEstado();
            totalesGlobales.merge(estadoCita, 1L, Long::sum);

            Medico medico = cita.getMedico();
            AcumuladorMedico acumulador = acumuladoresPorMedico.computeIfAbsent(
                    medico.getIdMedico(),
                    k -> new AcumuladorMedico(medico.getIdMedico(), medico.getNombresCompletos(), medico.getEspecialidad())
            );
            acumulador.registrar(estadoCita);
        }

        List<ResumenMedicoReporteResponse> resumenPorMedico = acumuladoresPorMedico.values()
                .stream()
                .map(AcumuladorMedico::aResponse)
                .sorted(Comparator.comparing(ResumenMedicoReporteResponse::nombreMedico, String.CASE_INSENSITIVE_ORDER))
                .toList();

        List<CitaResponse> detalleCitas = citas.stream()
                .map(CitaResponse::fromEntity)
                .toList();

        return new ReporteCitasResponse(
                fechaInicio,
                fechaFin,
                idMedico,
                estado,
                citas.size(),
                totalesGlobales.get(EstadoCita.PENDIENTE),
                totalesGlobales.get(EstadoCita.CONFIRMADA),
                totalesGlobales.get(EstadoCita.ATENDIDA),
                totalesGlobales.get(EstadoCita.CANCELADA),
                totalesGlobales.get(EstadoCita.NO_ASISTIO),
                resumenPorMedico,
                detalleCitas
        );
    }

    private static Map<EstadoCita, Long> inicializarContadores() {
        Map<EstadoCita, Long> mapa = new EnumMap<>(EstadoCita.class);
        for (EstadoCita estado : EstadoCita.values()) {
            mapa.put(estado, 0L);
        }
        return mapa;
    }

    private static final class AcumuladorMedico {
        private final Long idMedico;
        private final String nombreMedico;
        private final String especialidad;
        private long total;
        private final Map<EstadoCita, Long> porEstado = inicializarContadores();

        private AcumuladorMedico(Long idMedico, String nombreMedico, String especialidad) {
            this.idMedico = idMedico;
            this.nombreMedico = nombreMedico;
            this.especialidad = especialidad;
        }

        private void registrar(EstadoCita estado) {
            total++;
            porEstado.merge(estado, 1L, Long::sum);
        }

        private ResumenMedicoReporteResponse aResponse() {
            return new ResumenMedicoReporteResponse(
                    idMedico,
                    nombreMedico,
                    especialidad,
                    total,
                    porEstado.get(EstadoCita.PENDIENTE),
                    porEstado.get(EstadoCita.CONFIRMADA),
                    porEstado.get(EstadoCita.ATENDIDA),
                    porEstado.get(EstadoCita.CANCELADA),
                    porEstado.get(EstadoCita.NO_ASISTIO)
            );
        }
    }
}
