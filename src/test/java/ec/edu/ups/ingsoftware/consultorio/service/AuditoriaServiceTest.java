package ec.edu.ups.ingsoftware.consultorio.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ec.edu.ups.ingsoftware.consultorio.dto.BitacoraResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import ec.edu.ups.ingsoftware.consultorio.model.RegistroBitacora;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.model.repository.RegistroBitacoraRepository;
import ec.edu.ups.ingsoftware.consultorio.service.impl.AuditoriaServiceImpl;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AuditoriaServiceTest {

    private RegistroBitacoraRepository bitacoraRepository;
    private AuditoriaService auditoriaService;
    private Usuario usuarioRecepcion;

    @BeforeEach
    void setUp() {
        bitacoraRepository = mock(RegistroBitacoraRepository.class);
        Clock relojFijo = Clock.fixed(Instant.parse("2026-12-15T14:00:00Z"), ZoneId.of("America/Guayaquil"));
        auditoriaService = new AuditoriaServiceImpl(bitacoraRepository, relojFijo);

        usuarioRecepcion = new Usuario("recepcion", "Recepción", "recep@ups.edu.ec", "hash", RolUsuario.RECEPCIONISTA);
        usuarioRecepcion.setIdUsuario(2L);
    }

    @Test
    @DisplayName("RF-12: Registra evento inmutable con usuario, estado anterior/nuevo, motivo y fecha")
    void registraEventoDeBitacoraCorrectamente() {
        when(bitacoraRepository.save(any(RegistroBitacora.class))).thenAnswer(inv -> {
            RegistroBitacora reg = inv.getArgument(0);
            reg.setIdBitacora(50L);
            return reg;
        });

        RegistroBitacora guardado = auditoriaService.registrarEvento(
                8L,
                usuarioRecepcion,
                "CONFIRMACION",
                EstadoCita.PENDIENTE,
                EstadoCita.CONFIRMADA,
                "Paciente confirmó asistencia telefónicamente"
        );

        assertEquals(50L, guardado.getIdBitacora());
        assertEquals(8L, guardado.getIdCita());
        assertEquals("CONFIRMACION", guardado.getAccion());
        assertEquals("PENDIENTE", guardado.getEstadoAnterior());
        assertEquals("CONFIRMADA", guardado.getEstadoNuevo());
    }

    @Test
    @DisplayName("RF-12 y RNF-03: Registra consulta sensible por cédula y lista historial proyectado")
    void registraConsultaPorCedulaYListaHistorial() {
        when(bitacoraRepository.save(any(RegistroBitacora.class))).thenAnswer(inv -> inv.getArgument(0));
        RegistroBitacora consulta = auditoriaService.registrarConsulta(usuarioRecepcion, "0105554433", 8L, 2);
        assertEquals("CONSULTA_CEDULA", consulta.getAccion());
        assertTrue(consulta.getDetalleMotivo().contains("0105554433"));

        RegistroBitacora evento = new RegistroBitacora(
                8L, usuarioRecepcion, "CREACION", null, "PENDIENTE", "Cita inicial", LocalDateTime.now());
        evento.setIdBitacora(1L);
        when(bitacoraRepository.findByIdCitaOrderByFechaEventoAsc(8L)).thenReturn(List.of(evento));

        List<BitacoraResponse> historial = auditoriaService.listarHistorialCita(8L);
        assertEquals(1, historial.size());
        assertEquals("recepcion", historial.get(0).nombreUsuario());

        assertThrows(BusinessRuleException.class,
                () -> auditoriaService.registrarEvento(8L, usuarioRecepcion, "CAMBIO", null, null, "   "));
    }
}
