package ec.edu.ups.ingsoftware.consultorio.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ec.edu.ups.ingsoftware.consultorio.dto.CitaAtencionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaCancelarRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaConfirmarRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaReprogramarRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.exception.ForbiddenOperationException;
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

class CitaEstadosYAtencionTest {

    private CitaRepository citaRepository;
    private MedicoRepository medicoRepository;
    private RecordatorioInternoRepository recordatorioRepository;
    private PacienteService pacienteService;
    private AgendaService agendaService;
    private AuditoriaService auditoriaService;
    private ParametroService parametroService;
    private CitaService citaService;

    private Usuario recepcion;
    private Usuario usuarioMedico;
    private Usuario otroMedicoUsuario;
    private Paciente paciente;
    private Medico medico;

    @BeforeEach
    void setUp() {
        citaRepository = mock(CitaRepository.class);
        medicoRepository = mock(MedicoRepository.class);
        recordatorioRepository = mock(RecordatorioInternoRepository.class);
        pacienteService = mock(PacienteService.class);
        agendaService = mock(AgendaService.class);
        auditoriaService = mock(AuditoriaService.class);
        parametroService = mock(ParametroService.class);
        Clock relojFijo = Clock.fixed(Instant.parse("2026-12-15T13:00:00Z"), ZoneId.of("America/Guayaquil"));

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

        recepcion = new Usuario("recepcion", "Recepción", "recep@ups.edu.ec", "hash", RolUsuario.RECEPCIONISTA);
        recepcion.setIdUsuario(2L);

        usuarioMedico = new Usuario("dr.ortiz", "Dr. Ortiz", "dr@ups.edu.ec", "hash", RolUsuario.MEDICO);
        usuarioMedico.setIdUsuario(3L);

        otroMedicoUsuario = new Usuario("dr.otro", "Dr. Otro", "otro@ups.edu.ec", "hash", RolUsuario.MEDICO);
        otroMedicoUsuario.setIdUsuario(99L);

        paciente = new Paciente("0105554433", "Lucía Andrade", LocalDate.of(1994, 7, 19), "0994433221", "l@correo.ec");
        paciente.setIdPaciente(1L);

        medico = new Medico(usuarioMedico, "MSP-001", "Dr. Mauricio Ortiz", "Medicina General");
        medico.setIdMedico(1L);

        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));
        when(recordatorioRepository.save(any(RecordatorioInterno.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("RF-06: Confirma, reprograma con anticipación y cancela lógicamente liberando bloque y desactivando aviso")
    void confirmaReprogramaYCancelaCita() {
        Cita cita = new Cita(
                paciente, medico, recepcion,
                LocalDate.of(2026, 12, 21), LocalTime.of(8, 0), LocalTime.of(8, 30),
                "Control", LocalDateTime.now());
        cita.setIdCita(10L);

        RecordatorioInterno aviso = new RecordatorioInterno(cita, LocalDate.of(2026, 12, 21), "Aviso");
        when(citaRepository.findById(10L)).thenReturn(Optional.of(cita));
        when(recordatorioRepository.findByCitaIdCita(10L)).thenReturn(Optional.of(aviso));

        // 1. Confirmar PENDIENTE -> CONFIRMADA
        CitaResponse confirmada = citaService.confirmarCita(10L, new CitaConfirmarRequest("Confirmada por teléfono"), recepcion);
        assertEquals(EstadoCita.CONFIRMADA, confirmada.estado());

        // 2. Reprogramar CONFIRMADA -> nuevo bloque libre
        when(agendaService.calcularHoraFinBloqueAutorizado(1L, LocalDate.of(2026, 12, 22), LocalTime.of(10, 0)))
                .thenReturn(Optional.of(LocalTime.of(10, 30)));
        when(citaRepository.findByMedicoIdMedicoAndFechaAndEstadoNotOrderByHoraInicioAsc(
                1L, LocalDate.of(2026, 12, 22), EstadoCita.CANCELADA))
                .thenReturn(List.of());

        CitaResponse reprogramada = citaService.reprogramarCita(
                10L,
                new CitaReprogramarRequest(LocalDate.of(2026, 12, 22), LocalTime.of(10, 0), "Cambio de horario"),
                recepcion
        );
        assertEquals(EstadoCita.CONFIRMADA, reprogramada.estado());
        assertEquals(LocalDate.of(2026, 12, 22), reprogramada.fecha());
        assertEquals(LocalTime.of(10, 0), reprogramada.horaInicio());

        // 3. Cancelar -> CANCELADA y desactiva recordatorio sin borrar cita
        CitaResponse cancelada = citaService.cancelarCita(10L, new CitaCancelarRequest("Viaje"), recepcion);
        assertEquals(EstadoCita.CANCELADA, cancelada.estado());
        assertFalse(aviso.isActivo());
        verify(citaRepository, never()).delete(any());

        // 4. Intentar confirmar una cita ya cancelada falla con BusinessRuleException
        assertThrows(BusinessRuleException.class,
                () -> citaService.confirmarCita(10L, new CitaConfirmarRequest("Intento inválido"), recepcion));
    }

    @Test
    @DisplayName("RF-07: Solo el médico asignado cierra la cita como ATENDIDA o NO_ASISTIO")
    void validaCierreClinicoExclusivoDelMedicoAsignado() {
        Cita cita = new Cita(
                paciente, medico, recepcion,
                LocalDate.of(2026, 12, 21), LocalTime.of(8, 0), LocalTime.of(8, 30),
                "Control", LocalDateTime.now());
        cita.setIdCita(20L);
        cita.setEstado(EstadoCita.CONFIRMADA);

        when(citaRepository.findById(20L)).thenReturn(Optional.of(cita));
        when(recordatorioRepository.findByCitaIdCita(20L)).thenReturn(Optional.empty());

        // Otro medico no puede cerrar la cita -> ForbiddenOperationException (HTTP 403)
        assertThrows(ForbiddenOperationException.class,
                () -> citaService.registrarAtencion(
                        20L,
                        new CitaAtencionRequest(EstadoCita.ATENDIDA, "Intento ajeno"),
                        otroMedicoUsuario));

        // Estado distinto a ATENDIDA/NO_ASISTIO -> BusinessRuleException
        assertThrows(BusinessRuleException.class,
                () -> citaService.registrarAtencion(
                        20L,
                        new CitaAtencionRequest(EstadoCita.CANCELADA, "Estado inválido para médico"),
                        usuarioMedico));

        // Medico asignado cierra como ATENDIDA con observacion
        CitaResponse cerrada = citaService.registrarAtencion(
                20L,
                new CitaAtencionRequest(EstadoCita.ATENDIDA, "Paciente estable, próxima revisión en 30 días"),
                usuarioMedico);
        assertEquals(EstadoCita.ATENDIDA, cerrada.estado());
        assertEquals("Paciente estable, próxima revisión en 30 días", cerrada.observacionAtencion());
    }
}
