package ec.edu.ups.ingsoftware.consultorio.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ec.edu.ups.ingsoftware.consultorio.dto.HorarioActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.HorarioRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.HorarioResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.MedicoRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.MedicoResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.exception.ConflictException;
import ec.edu.ups.ingsoftware.consultorio.model.HorarioMedico;
import ec.edu.ups.ingsoftware.consultorio.model.Medico;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.model.repository.HorarioMedicoRepository;
import ec.edu.ups.ingsoftware.consultorio.model.repository.MedicoRepository;
import ec.edu.ups.ingsoftware.consultorio.service.impl.AgendaServiceImpl;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AgendaServiceTest {

    private MedicoRepository medicoRepository;
    private HorarioMedicoRepository horarioRepository;
    private UsuarioService usuarioService;
    private ParametroService parametroService;
    private AgendaService agendaService;

    @BeforeEach
    void setUp() {
        medicoRepository = mock(MedicoRepository.class);
        horarioRepository = mock(HorarioMedicoRepository.class);
        usuarioService = mock(UsuarioService.class);
        parametroService = mock(ParametroService.class);
        agendaService = new AgendaServiceImpl(medicoRepository, horarioRepository, usuarioService, parametroService);
    }

    @Test
    @DisplayName("RF-03: Rechaza vincular médico a un usuario sin rol MEDICO")
    void rechazaMedicoConUsuarioDeOtroRol() {
        Usuario recepcion = new Usuario(
                "recepcion",
                "Operador Recepción",
                "recep@ups.edu.ec",
                "hash",
                RolUsuario.RECEPCIONISTA);
        recepcion.setIdUsuario(2L);

        when(medicoRepository.existsByCodigoRegistroIgnoreCase("MSP-009")).thenReturn(false);
        when(usuarioService.obtenerEntidadPorId(2L)).thenReturn(recepcion);

        MedicoRegistroRequest req = new MedicoRegistroRequest(
                2L,
                "MSP-009",
                "Prueba Rol Incorrecto",
                "Cardiología"
        );

        assertThrows(BusinessRuleException.class, () -> agendaService.registrarMedico(req));
        verify(medicoRepository, never()).save(any());
    }

    @Test
    @DisplayName("RF-03: Registra médico válido vinculado a usuario MEDICO")
    void registraMedicoConUsuarioMedicoValido() {
        Usuario uMedico = new Usuario("dr.mejia", "Dr. Fernando Mejía", "fmejia@ups.edu.ec", "hash", RolUsuario.MEDICO);
        uMedico.setIdUsuario(5L);

        when(medicoRepository.existsByCodigoRegistroIgnoreCase("MSP-005")).thenReturn(false);
        when(usuarioService.obtenerEntidadPorId(5L)).thenReturn(uMedico);
        when(medicoRepository.existsByUsuarioIdUsuario(5L)).thenReturn(false);
        when(medicoRepository.save(any(Medico.class))).thenAnswer(inv -> {
            Medico m = inv.getArgument(0);
            m.setIdMedico(12L);
            return m;
        });

        MedicoResponse res = agendaService.registrarMedico(
                new MedicoRegistroRequest(5L, "MSP-005", "Dr. Fernando Mejía", "Pediatría"));

        assertEquals(12L, res.idMedico());
        assertEquals(5L, res.idUsuario());
        assertEquals("dr.mejia", res.nombreUsuario());
        assertEquals("Pediatría", res.especialidad());
    }

    @Test
    @DisplayName("RF-03 y DA-01: Rechaza horarios solapados y permite bloques contiguos sin cruce")
    void validaReglaNoOverlapEnHorariosYLimites() {
        Medico medico = new Medico(null, "MSP-010", "Dra. Elena Torres", "Dermatología");
        medico.setIdMedico(1L);

        HorarioMedico manana = new HorarioMedico(
                medico,
                DayOfWeek.MONDAY,
                LocalTime.of(8, 0),
                LocalTime.of(12, 0),
                30);
        manana.setIdHorario(100L);

        when(medicoRepository.findById(1L)).thenReturn(Optional.of(medico));
        when(horarioRepository.findByMedicoIdMedicoAndDiaSemanaAndActivoTrueOrderByHoraInicioAsc(1L, DayOfWeek.MONDAY))
                .thenReturn(List.of(manana));

        // Solapamiento parcial: 10:00-14:00 cruza con 08:00-12:00 -> ConflictException
        HorarioRegistroRequest solapado = new HorarioRegistroRequest(
                DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(14, 0), 30);
        assertThrows(ConflictException.class, () -> agendaService.configurarHorario(1L, solapado));

        // Valor limite contiguo: 12:00-16:00 no se solapa con [08:00, 12:00) -> Valido
        when(horarioRepository.save(any(HorarioMedico.class))).thenAnswer(inv -> {
            HorarioMedico h = inv.getArgument(0);
            h.setIdHorario(101L);
            return h;
        });
        HorarioRegistroRequest contiguo = new HorarioRegistroRequest(
                DayOfWeek.MONDAY, LocalTime.of(12, 0), LocalTime.of(16, 0), 30);
        HorarioResponse creado = agendaService.configurarHorario(1L, contiguo);
        assertEquals(101L, creado.idHorario());
        assertEquals(LocalTime.of(12, 0), creado.horaInicio());

        // Modificacion del mismo horario (id 100) extendiendo a 12:30 -> No se auto-solapa consigo mismo
        when(horarioRepository.findById(100L)).thenReturn(Optional.of(manana));
        HorarioActualizacionRequest edicion = new HorarioActualizacionRequest(
                DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 30), 30, true);
        HorarioResponse actualizado = agendaService.modificarHorario(100L, edicion);
        assertEquals(LocalTime.of(12, 30), actualizado.horaFin());
    }

    @Test
    @DisplayName("RF-03 y RF-04: Calcula bloques autorizados exactos y rechaza horaFin <= horaInicio")
    void calculaBloquesAutorizadosYValidaRangoInverso() {
        Medico medico = new Medico(null, "MSP-011", "Dr. Luis Vera", "Traumatología");
        medico.setIdMedico(2L);

        HorarioMedico horario = new HorarioMedico(
                medico,
                DayOfWeek.WEDNESDAY,
                LocalTime.of(9, 0),
                LocalTime.of(10, 30),
                30);

        when(medicoRepository.findById(2L)).thenReturn(Optional.of(medico));
        when(horarioRepository.findByMedicoIdMedicoAndDiaSemanaAndActivoTrueOrderByHoraInicioAsc(2L, DayOfWeek.WEDNESDAY))
                .thenReturn(List.of(horario));

        // 2026-12-16 es miercoles
        LocalDate miercoles = LocalDate.of(2026, 12, 16);
        assertTrue(agendaService.validarBloqueAutorizado(2L, miercoles, LocalTime.of(9, 0)));
        assertTrue(agendaService.validarBloqueAutorizado(2L, miercoles, LocalTime.of(10, 0)));
        assertFalse(agendaService.validarBloqueAutorizado(2L, miercoles, LocalTime.of(10, 30)));
        assertEquals(3, agendaService.obtenerBloquesAutorizados(2L, miercoles).size());

        HorarioRegistroRequest rangoInverso = new HorarioRegistroRequest(
                DayOfWeek.WEDNESDAY, LocalTime.of(12, 0), LocalTime.of(11, 0), 30);
        assertThrows(BusinessRuleException.class, () -> agendaService.configurarHorario(2L, rangoInverso));
    }
}
