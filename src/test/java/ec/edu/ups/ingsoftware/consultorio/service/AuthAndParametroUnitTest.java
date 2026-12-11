package ec.edu.ups.ingsoftware.consultorio.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ec.edu.ups.ingsoftware.consultorio.dto.LoginRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.ParametroActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.SesionResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.exception.ForbiddenOperationException;
import ec.edu.ups.ingsoftware.consultorio.exception.UnauthorizedException;
import ec.edu.ups.ingsoftware.consultorio.model.ParametroSistema;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.model.repository.ParametroSistemaRepository;
import ec.edu.ups.ingsoftware.consultorio.model.repository.UsuarioRepository;
import ec.edu.ups.ingsoftware.consultorio.service.impl.AuthServiceImpl;
import ec.edu.ups.ingsoftware.consultorio.service.impl.ParametroServiceImpl;
import java.time.*;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthAndParametroUnitTest {

    private static final class RelojAjustable extends Clock {
        private Instant instanteActual;
        private final ZoneId zona;

        private RelojAjustable(Instant inicial, ZoneId zona) {
            this.instanteActual = inicial;
            this.zona = zona;
        }

        void avanzarMinutos(long minutos) {
            this.instanteActual = this.instanteActual.plus(Duration.ofMinutes(minutos));
        }

        @Override
        public ZoneId getZone() {
            return zona;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return new RelojAjustable(instanteActual, zone);
        }

        @Override
        public Instant instant() {
            return instanteActual;
        }
    }

    @Test
    @DisplayName("RNF-02 y RF-01: Expira sesión tras 15 min de inactividad y restringe permisos por rol")
    void verificaExpiracionPorInactividadYControlDeRoles() {
        UsuarioRepository repoUsuarios = mock(UsuarioRepository.class);
        ParametroService servicioParametros = mock(ParametroService.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder(4);
        RelojAjustable reloj = new RelojAjustable(
                Instant.parse("2026-12-11T14:00:00Z"),
                ZoneId.of("America/Guayaquil"));

        Usuario recepcionista = new Usuario(
                "recepcion",
                "Operador Recepción",
                "recep@ups.edu.ec",
                encoder.encode("ClaveSegura1*"),
                RolUsuario.RECEPCIONISTA);
        recepcionista.setIdUsuario(2L);

        when(repoUsuarios.findByNombreUsuarioIgnoreCase("recepcion")).thenReturn(Optional.of(recepcionista));
        when(repoUsuarios.findById(2L)).thenReturn(Optional.of(recepcionista));
        when(servicioParametros.obtenerValorEntero(ParametroService.CLAVE_TIMEOUT_SESION_MIN, 15)).thenReturn(15);

        AuthService authService = new AuthServiceImpl(repoUsuarios, servicioParametros, encoder, reloj);

        SesionResponse sesion = authService.iniciarSesion(new LoginRequest("recepcion", "ClaveSegura1*"));
        assertTrue(sesion.modulosAutorizados().contains("AGENDA"));
        assertTrue(sesion.modulosAutorizados().contains("PACIENTES"));
        assertFalse(sesion.modulosAutorizados().contains("USUARIOS"));

        assertThrows(ForbiddenOperationException.class,
                () -> authService.verificarSesionYRol(sesion.token(), RolUsuario.ADMINISTRADOR));

        reloj.avanzarMinutos(14);
        assertNotNull(authService.verificarSesionActiva(sesion.token()));

        reloj.avanzarMinutos(16);
        assertThrows(UnauthorizedException.class,
                () -> authService.verificarSesionActiva(sesion.token()));
    }

    @Test
    @DisplayName("Sección 3.4: Análisis de valores límite sobre anticipación mínima de cancelación")
    void validaValoresLimiteDeAnticipacionYParametrosInvalidos() {
        ParametroSistemaRepository repoParametros = mock(ParametroSistemaRepository.class);
        UsuarioService servicioUsuarios = mock(UsuarioService.class);
        RelojAjustable reloj = new RelojAjustable(
                Instant.parse("2026-12-11T13:00:00Z"),
                ZoneId.of("America/Guayaquil"));

        ParametroSistema paramAnticipacion = new ParametroSistema(
                ParametroService.CLAVE_ANTICIPACION_CANCELACION_HRS,
                "2",
                "Anticipación mínima",
                null);
        ParametroSistema paramDuracion = new ParametroSistema(
                ParametroService.CLAVE_DURACION_BLOQUE_MIN,
                "30",
                "Duración bloque",
                null);

        when(repoParametros.findById(ParametroService.CLAVE_ANTICIPACION_CANCELACION_HRS))
                .thenReturn(Optional.of(paramAnticipacion));
        when(repoParametros.findById(ParametroService.CLAVE_DURACION_BLOQUE_MIN))
                .thenReturn(Optional.of(paramDuracion));

        ParametroService parametroService = new ParametroServiceImpl(repoParametros, servicioUsuarios, reloj);

        assertDoesNotThrow(() -> parametroService.validarAnticipacion(
                LocalDate.of(2026, 12, 11),
                LocalTime.of(10, 0)));

        assertThrows(BusinessRuleException.class, () -> parametroService.validarAnticipacion(
                LocalDate.of(2026, 12, 11),
                LocalTime.of(9, 59)));

        assertThrows(BusinessRuleException.class, () -> parametroService.actualizarParametro(
                ParametroService.CLAVE_DURACION_BLOQUE_MIN,
                new ParametroActualizacionRequest("0"),
                1L));
    }
}
