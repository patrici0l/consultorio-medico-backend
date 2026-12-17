package ec.edu.ups.ingsoftware.consultorio.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import ec.edu.ups.ingsoftware.consultorio.dto.AgendaFiltradaResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.RecordatorioResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.ReporteCitasResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.exception.ForbiddenOperationException;
import ec.edu.ups.ingsoftware.consultorio.exception.ResourceNotFoundException;
import ec.edu.ups.ingsoftware.consultorio.model.Cita;
import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import ec.edu.ups.ingsoftware.consultorio.model.Medico;
import ec.edu.ups.ingsoftware.consultorio.model.Paciente;
import ec.edu.ups.ingsoftware.consultorio.model.RecordatorioInterno;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.model.repository.CitaRepository;
import ec.edu.ups.ingsoftware.consultorio.model.repository.MedicoRepository;
import ec.edu.ups.ingsoftware.consultorio.model.repository.RecordatorioInternoRepository;
import ec.edu.ups.ingsoftware.consultorio.service.impl.CitaServiceImpl;
import ec.edu.ups.ingsoftware.consultorio.service.impl.RecordatorioServiceImpl;
import ec.edu.ups.ingsoftware.consultorio.service.impl.ReporteServiceImpl;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RecordatorioYReporteServiceTest {

    private CitaRepository citaRepository;
    private MedicoRepository medicoRepository;
    private RecordatorioInternoRepository recordatorioRepository;
    private PacienteService pacienteService;
    private AgendaService agendaService;
    private AuditoriaService auditoriaService;
    private ParametroService parametroService;
    private Clock relojFijo;

    private CitaService citaService;
    private RecordatorioService recordatorioService;
    private ReporteService reporteService;

    private Usuario recepcion;
    private Usuario usuarioMedico;
    private Paciente paciente;
    private Medico medico1;
    private Medico medico2;

    @BeforeEach
    void setUp() {
        citaRepository = mock(CitaRepository.class);
        medicoRepository = mock(MedicoRepository.class);
        recordatorioRepository = mock(RecordatorioInternoRepository.class);
        pacienteService = mock(PacienteService.class);
        agendaService = mock(AgendaService.class);
        auditoriaService = mock(AuditoriaService.class);
        parametroService = mock(ParametroService.class);
        relojFijo = Clock.fixed(Instant.parse("2026-12-16T15:00:00Z"), ZoneId.of("America/Guayaquil"));

        citaService = new CitaServiceImpl(
                citaRepository,
                medicoRepository,
                recordatorioRepository,
                pacienteService,
                agendaService,
                auditoriaService,
                parametroService,
                relojFijo
        );
        recordatorioService = new RecordatorioServiceImpl(
                recordatorioRepository,
                citaRepository,
                parametroService,
                auditoriaService,
                relojFijo
        );
        reporteService = new ReporteServiceImpl(citaRepository, agendaService);

        recepcion = new Usuario("recepcion", "Operador Recepción", "recep@ups.edu.ec", "hash", RolUsuario.RECEPCIONISTA);
        recepcion.setIdUsuario(2L);

        usuarioMedico = new Usuario("dr.ortiz", "Dr. Mauricio Ortiz", "mortiz@ups.edu.ec", "hash", RolUsuario.MEDICO);
        usuarioMedico.setIdUsuario(3L);

        paciente = new Paciente("0105554433", "Lucía Andrade", LocalDate.of(1994, 7, 19), "0994433221", "l@correo.ec");
        paciente.setIdPaciente(1L);

        medico1 = new Medico(usuarioMedico, "MSP-001", "Dr. Mauricio Ortiz", "Medicina General");
        medico1.setIdMedico(1L);

        medico2 = new Medico(null, "MSP-002", "Dra. Sofía Andrade", "Pediatría");
        medico2.setIdMedico(2L);
    }

    @Test
    @DisplayName("RF-09: Busca agenda filtrada con conteo exacto y restringe al médico a su propia agenda")
    void buscaAgendaFiltradaYRestringeMedico() {
        LocalDate fecha = LocalDate.of(2026, 12, 21);
        Cita cita = construirCita(10L, medico1, fecha, LocalTime.of(8, 0), EstadoCita.CONFIRMADA);

        when(agendaService.obtenerEntidadMedicoPorId(1L)).thenReturn(medico1);
        when(citaRepository.buscarAgendaFiltrada(fecha, 1L, EstadoCita.CONFIRMADA)).thenReturn(List.of(cita));

        AgendaFiltradaResponse resRecepcion = citaService.buscarAgenda(fecha, 1L, EstadoCita.CONFIRMADA, recepcion);
        assertEquals(1, resRecepcion.totalResultados());
        assertEquals(1L, resRecepcion.idMedicoFiltro());
        assertEquals(EstadoCita.CONFIRMADA, resRecepcion.estadoFiltro());
        assertEquals(1, resRecepcion.citas().size());

        when(medicoRepository.findByUsuarioIdUsuario(3L)).thenReturn(Optional.of(medico1));
        when(citaRepository.buscarAgendaFiltrada(fecha, 1L, null)).thenReturn(List.of(cita));

        AgendaFiltradaResponse resMedicoPropio = citaService.buscarAgenda(fecha, null, null, usuarioMedico);
        assertEquals(1, resMedicoPropio.totalResultados());
        assertEquals(1L, resMedicoPropio.idMedicoFiltro());

        assertThrows(ForbiddenOperationException.class,
                () -> citaService.buscarAgenda(fecha, 2L, null, usuarioMedico));
    }

    @Test
    @DisplayName("RF-10 y DA-04: Lista recordatorios configurados, crea faltantes, marca revisado y valida errores")
    void gestionaRecordatoriosDiaSiguienteYRevision() {
        LocalDate manana = LocalDate.of(2026, 12, 17);
        Cita citaConfirmada = construirCita(11L, medico1, manana, LocalTime.of(9, 0), EstadoCita.CONFIRMADA);
        Cita citaPendiente = construirCita(12L, medico2, manana, LocalTime.of(10, 0), EstadoCita.PENDIENTE);
        Cita citaCancelada = construirCita(13L, medico1, manana, LocalTime.of(11, 0), EstadoCita.CANCELADA);

        when(parametroService.obtenerValorTexto(ParametroService.CLAVE_ESTADOS_RECORDATORIO, "CONFIRMADA,PENDIENTE"))
                .thenReturn("CONFIRMADA,PENDIENTE");
        when(citaRepository.findByFechaAndEstadoInOrderByHoraInicioAsc(
                eq(manana), eq(List.of(EstadoCita.CONFIRMADA, EstadoCita.PENDIENTE))))
                .thenReturn(List.of(citaConfirmada, citaPendiente));
        when(recordatorioRepository.findByCitaIdCita(11L)).thenReturn(Optional.empty());
        when(recordatorioRepository.findByCitaIdCita(12L))
                .thenReturn(Optional.of(new RecordatorioInterno(citaPendiente, manana, "Aviso existente")));
        when(recordatorioRepository.save(any(RecordatorioInterno.class))).thenAnswer(inv -> {
            RecordatorioInterno r = inv.getArgument(0);
            if (r.getIdRecordatorio() == null) {
                r.setIdRecordatorio(100L);
            }
            return r;
        });

        RecordatorioInterno rec1 = new RecordatorioInterno(citaConfirmada, manana, "Aviso 1");
        rec1.setIdRecordatorio(100L);
        RecordatorioInterno rec2 = new RecordatorioInterno(citaPendiente, manana, "Aviso 2");
        rec2.setIdRecordatorio(101L);
        RecordatorioInterno recCancelado = new RecordatorioInterno(citaCancelada, manana, "Aviso cancelado");
        recCancelado.setIdRecordatorio(102L);

        when(recordatorioRepository.findActivosPorFechaObjetivo(manana))
                .thenReturn(List.of(rec1, rec2, recCancelado));

        List<RecordatorioResponse> listado = recordatorioService.listarRecordatoriosDiaSiguiente(null);
        assertEquals(2, listado.size());
        verify(recordatorioRepository, times(1)).save(any(RecordatorioInterno.class));

        when(recordatorioRepository.findById(100L)).thenReturn(Optional.of(rec1));
        RecordatorioResponse revisado = recordatorioService.marcarComoRevisado(100L, recepcion);
        assertTrue(revisado.revisado());
        assertEquals("recepcion", revisado.usuarioRevisa());
        assertNotNull(revisado.fechaRevision());
        verify(auditoriaService).registrarEvento(
                eq(11L), eq(recepcion), eq("REVISION_RECORDATORIO"),
                eq(EstadoCita.CONFIRMADA), eq(EstadoCita.CONFIRMADA), anyString());

        RecordatorioInterno inactivo = new RecordatorioInterno(citaCancelada, manana, "Inactivo");
        inactivo.setIdRecordatorio(102L);
        inactivo.desactivarAviso();
        when(recordatorioRepository.findById(102L)).thenReturn(Optional.of(inactivo));
        assertThrows(BusinessRuleException.class, () -> recordatorioService.marcarComoRevisado(102L, recepcion));

        when(recordatorioRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> recordatorioService.marcarComoRevisado(999L, recepcion));
    }

    @Test
    @DisplayName("RF-11: Calcula totales consolidados por estado y médico, validando rango de fechas")
    void generaReporteConsolidadoYValidaRangoDeFechas() {
        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fin = LocalDate.of(2026, 12, 31);

        assertThrows(BusinessRuleException.class,
                () -> reporteService.generarReporteCitas(fin, inicio, null, null));

        List<Cita> citas = List.of(
                construirCita(1L, medico1, LocalDate.of(2026, 12, 10), LocalTime.of(8, 0), EstadoCita.ATENDIDA),
                construirCita(2L, medico1, LocalDate.of(2026, 12, 11), LocalTime.of(8, 30), EstadoCita.CANCELADA),
                construirCita(3L, medico2, LocalDate.of(2026, 12, 12), LocalTime.of(9, 0), EstadoCita.NO_ASISTIO),
                construirCita(4L, medico2, LocalDate.of(2026, 12, 13), LocalTime.of(9, 30), EstadoCita.CONFIRMADA),
                construirCita(5L, medico1, LocalDate.of(2026, 12, 14), LocalTime.of(10, 0), EstadoCita.PENDIENTE)
        );
        when(citaRepository.buscarParaReporte(inicio, fin, null, null)).thenReturn(citas);

        ReporteCitasResponse reporte = reporteService.generarReporteCitas(inicio, fin, null, null);
        assertEquals(5, reporte.totalCitas());
        assertEquals(1, reporte.totalPendientes());
        assertEquals(1, reporte.totalConfirmadas());
        assertEquals(1, reporte.totalAtendidas());
        assertEquals(1, reporte.totalCanceladas());
        assertEquals(1, reporte.totalNoAsistio());
        assertEquals(2, reporte.resumenPorMedico().size());
        assertEquals(5, reporte.detalleCitas().size());
    }

    private Cita construirCita(
            Long idCita,
            Medico medico,
            LocalDate fecha,
            LocalTime horaInicio,
            EstadoCita estado
    ) {
        Cita cita = new Cita(
                paciente,
                medico,
                recepcion,
                fecha,
                horaInicio,
                horaInicio.plusMinutes(30),
                "Control médico",
                LocalDateTime.of(2026, 12, 15, 9, 0)
        );
        cita.setIdCita(idCita);
        cita.setEstado(estado);
        return cita;
    }
}
