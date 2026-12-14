package ec.edu.ups.ingsoftware.consultorio.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ec.edu.ups.ingsoftware.consultorio.dto.PacienteRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.PacienteResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.ConflictException;
import ec.edu.ups.ingsoftware.consultorio.exception.ResourceNotFoundException;
import ec.edu.ups.ingsoftware.consultorio.model.Paciente;
import ec.edu.ups.ingsoftware.consultorio.model.repository.PacienteRepository;
import ec.edu.ups.ingsoftware.consultorio.service.impl.PacienteServiceImpl;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PacienteServiceTest {

    private PacienteRepository pacienteRepository;
    private PacienteService pacienteService;

    @BeforeEach
    void setUp() {
        pacienteRepository = mock(PacienteRepository.class);
        Clock relojFijo = Clock.fixed(Instant.parse("2026-12-14T15:00:00Z"), ZoneId.of("America/Guayaquil"));
        pacienteService = new PacienteServiceImpl(pacienteRepository, relojFijo);
    }

    @Test
    @DisplayName("RF-02: Registra paciente nuevo normalizando datos y verifica ausencia de duplicados")
    void registraPacienteNuevoCorrectamente() {
        PacienteRegistroRequest req = new PacienteRegistroRequest(
                "0104567890",
                "  Ana Lucía Gómez  ",
                LocalDate.of(1998, 3, 22),
                " 0991122334 ",
                "ANA.GOMEZ@CORREO.EC"
        );

        when(pacienteRepository.findByCedula("0104567890")).thenReturn(Optional.empty());
        when(pacienteRepository.save(any(Paciente.class))).thenAnswer(inv -> {
            Paciente p = inv.getArgument(0);
            p.setIdPaciente(10L);
            return p;
        });

        PacienteResponse res = pacienteService.registrarPaciente(req);

        assertEquals(10L, res.idPaciente());
        assertEquals("0104567890", res.cedula());
        assertEquals("Ana Lucía Gómez", res.nombresCompletos());
        assertEquals("ana.gomez@correo.ec", res.correo());
        assertTrue(res.activo());
    }

    @Test
    @DisplayName("RF-02: Rechaza cédula duplicada indicando el paciente encontrado en base")
    void rechazaCedulaDuplicadaInformandoPacienteExistente() {
        Paciente existente = new Paciente(
                "0104567890",
                "Carlos Alberto Paredes",
                LocalDate.of(1990, 8, 10),
                "0987654321",
                "cparedes@correo.ec"
        );
        existente.setIdPaciente(4L);

        when(pacienteRepository.findByCedula("0104567890")).thenReturn(Optional.of(existente));

        PacienteRegistroRequest req = new PacienteRegistroRequest(
                "0104567890",
                "Otro Nombre",
                LocalDate.of(1995, 1, 1),
                "0990001112",
                "otro@correo.ec"
        );

        ConflictException ex = assertThrows(ConflictException.class, () -> pacienteService.registrarPaciente(req));
        assertTrue(ex.getMessage().contains("Carlos Alberto Paredes"));
        assertTrue(ex.getMessage().contains("0104567890"));
        verify(pacienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("RF-02: Lanza ResourceNotFoundException al buscar una cédula inexistente")
    void lanzaExcepcionCuandoCedulaNoExiste() {
        when(pacienteRepository.findByCedula("9999999999")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> pacienteService.buscarPorCedula("9999999999"));
    }
}
