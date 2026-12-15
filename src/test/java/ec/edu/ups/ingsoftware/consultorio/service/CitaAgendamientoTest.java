package ec.edu.ups.ingsoftware.consultorio.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ec.edu.ups.ingsoftware.consultorio.dto.BloqueHorarioResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaCreacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.DisponibilidadResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.exception.ConflictException;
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

class CitaAgendamientoTest {

    private CitaRepository citaRepository;
    private MedicoRepository medicoRepository;
    private RecordatorioInternoRepository recordatorioRepository;
    private PacienteService pacienteService;
    private AgendaService agendaService;
    private AuditoriaService auditoriaService;
    private ParametroService parametroService;
    private CitaService citaService;

    private Usuario recepcion;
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

        paciente = new Paciente("0105554433", "Lucía Andrade", LocalDate.of(1994, 7, 19), "0994433221", "l@correo.ec");
        paciente.setIdPaciente(1L);

        medico = new Medico(null, "MSP-001", "Dr. Mauricio Ortiz", "Medicina General");
        medico.setIdMedico(1L);
    }

    @Test
    @DisplayName("RF-04: Consulta disponibilidad diferenciando bloques libres y ocupados")
    void consultaDisponibilidadDiferenciandoLibresYOcupados() {
        LocalDate fecha = LocalDate.of(2026, 12, 21);
        Cita citaOcupada = new Cita(
                paciente,
                medico,
                recepcion,
                fecha,
                LocalTime.of(8, 30),
                LocalTime.of(9, 0),
                "Control",
                LocalDateTime.now()
        );
        citaOcupada.setIdCita(10L);

        when(agendaService.obtenerEntidadMedicoPorId(1L)).thenReturn(medico);
        when(agendaService.obtenerBloquesAutorizados(1L, fecha)).thenReturn(List.of(
                new BloqueHorarioResponse(LocalTime.of(8, 0), LocalTime.of(8, 30)),
                new BloqueHorarioResponse(LocalTime.of(8, 30), LocalTime.of(9, 0)),
                new BloqueHorarioResponse(LocalTime.of(9, 0), LocalTime.of(9, 30))
        ));
        when(citaRepository.findByMedicoIdMedicoAndFechaAndEstadoNotOrderByHoraInicioAsc(1L, fecha, EstadoCita.CANCELADA))
                .thenReturn(List.of(citaOcupada));

        DisponibilidadResponse disp = citaService.consultarDisponibilidad(1L, fecha);

        assertEquals(2, disp.totalLibres());
        assertEquals(1, disp.totalOcupados());
        assertTrue(disp.bloques().get(0).disponible());
        assertFalse(disp.bloques().get(1).disponible());
        assertEquals("OCUPADO", disp.bloques().get(1).estadoOcupacion());
    }

    @Test
    @DisplayName("RF-05 y DA-01: Crea cita en bloque libre y rechaza cruce de horario con ConflictException")
    void agendaCitaYRechazaCruceHorario() {
        LocalDate fecha = LocalDate.of(2026, 12, 21);
        LocalTime hora = LocalTime.of(9, 0);
        CitaCreacionRequest req = new CitaCreacionRequest(1L, 1L, fecha, hora, "Control preventivo");

        when(pacienteService.obtenerEntidadPorId(1L)).thenReturn(paciente);
        when(medicoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(medico));
        when(agendaService.calcularHoraFinBloqueAutorizado(1L, fecha, hora))
                .thenReturn(Optional.of(LocalTime.of(9, 30)));
        when(citaRepository.findByMedicoIdMedicoAndFechaAndEstadoNotOrderByHoraInicioAsc(1L, fecha, EstadoCita.CANCELADA))
                .thenReturn(List.of());
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> {
            Cita c = inv.getArgument(0);
            c.setIdCita(25L);
            return c;
        });
        when(recordatorioRepository.findByCitaIdCita(25L)).thenReturn(Optional.empty());
        when(recordatorioRepository.save(any(RecordatorioInterno.class))).thenAnswer(inv -> inv.getArgument(0));

        CitaResponse creada = citaService.crearCita(req, recepcion);

        assertEquals(25L, creada.idCita());
        assertEquals(EstadoCita.PENDIENTE, creada.estado());
        verify(auditoriaService).registrarEvento(eq(25L), eq(recepcion), eq("CREACION"), isNull(), eq(EstadoCita.PENDIENTE), anyString());

        // Segundo intento en el mismo horario encuentra cita activa y lanza ConflictException (HTTP 409)
        Cita existente = new Cita(paciente, medico, recepcion, fecha, hora, LocalTime.of(9, 30), "Control", LocalDateTime.now());
        existente.setIdCita(25L);
        when(citaRepository.findByMedicoIdMedicoAndFechaAndEstadoNotOrderByHoraInicioAsc(1L, fecha, EstadoCita.CANCELADA))
                .thenReturn(List.of(existente));

        assertThrows(ConflictException.class, () -> citaService.crearCita(req, recepcion));
    }

    @Test
    @DisplayName("RF-04: Rechaza citas en fecha/hora pasada o fuera de horario autorizado")
    void rechazaCitaEnPasadoOFueraDeHorario() {
        CitaCreacionRequest pasada = new CitaCreacionRequest(
                1L, 1L, LocalDate.of(2026, 12, 14), LocalTime.of(10, 0), "Control");
        assertThrows(BusinessRuleException.class, () -> citaService.crearCita(pasada, recepcion));

        LocalDate futura = LocalDate.of(2026, 12, 21);
        CitaCreacionRequest fueraHorario = new CitaCreacionRequest(1L, 1L, futura, LocalTime.of(21, 0), "Control");
        when(pacienteService.obtenerEntidadPorId(1L)).thenReturn(paciente);
        when(medicoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(medico));
        when(agendaService.calcularHoraFinBloqueAutorizado(1L, futura, LocalTime.of(21, 0)))
                .thenReturn(Optional.empty());

        assertThrows(BusinessRuleException.class, () -> citaService.crearCita(fueraHorario, recepcion));
    }
}
