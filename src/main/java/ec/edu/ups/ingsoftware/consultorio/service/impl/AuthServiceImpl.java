package ec.edu.ups.ingsoftware.consultorio.service.impl;

import ec.edu.ups.ingsoftware.consultorio.dto.LoginRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.SesionResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.ForbiddenOperationException;
import ec.edu.ups.ingsoftware.consultorio.exception.UnauthorizedException;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.model.repository.UsuarioRepository;
import ec.edu.ups.ingsoftware.consultorio.service.AuthService;
import ec.edu.ups.ingsoftware.consultorio.service.ParametroService;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private static final int TIMEOUT_POR_DEFECTO_MIN = 15;

    private final UsuarioRepository usuarioRepository;
    private final ParametroService parametroService;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final Map<String, SesionActiva> sesionesActivas = new ConcurrentHashMap<>();

    public AuthServiceImpl(
            UsuarioRepository usuarioRepository,
            ParametroService parametroService,
            PasswordEncoder passwordEncoder,
            Clock clock
    ) {
        this.usuarioRepository = usuarioRepository;
        this.parametroService = parametroService;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    public SesionResponse iniciarSesion(LoginRequest request) {
        String nombreUsuario = request.nombreUsuario() == null ? "" : request.nombreUsuario().trim();
        Usuario usuario = usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new UnauthorizedException("Credenciales inválidas o cuenta inactiva"));

        if (!passwordEncoder.matches(request.clave(), usuario.getPasswordHash())) {
            throw new UnauthorizedException("Credenciales inválidas o cuenta inactiva");
        }

        int timeoutMin = obtenerTimeoutMinutos();
        Instant ahora = Instant.now(clock);
        String token = UUID.randomUUID().toString();
        sesionesActivas.put(token, new SesionActiva(usuario.getIdUsuario(), ahora));

        return construirSesionResponse(token, usuario, ahora.plus(Duration.ofMinutes(timeoutMin)));
    }

    @Override
    public Usuario verificarSesionActiva(String token) {
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("Token de sesión requerido en el encabezado X-Session-Token");
        }

        SesionActiva sesion = sesionesActivas.get(token.trim());
        if (sesion == null) {
            throw new UnauthorizedException("Sesión no válida o cerrada previamente");
        }

        int timeoutMin = obtenerTimeoutMinutos();
        Instant ahora = Instant.now(clock);
        if (ahora.isAfter(sesion.ultimoAcceso().plus(Duration.ofMinutes(timeoutMin)))) {
            sesionesActivas.remove(token.trim());
            throw new UnauthorizedException("La sesión expiró por inactividad (" + timeoutMin + " minutos)");
        }

        Usuario usuario = usuarioRepository.findById(sesion.idUsuario())
                .filter(Usuario::isActivo)
                .orElseThrow(() -> {
                    sesionesActivas.remove(token.trim());
                    return new UnauthorizedException("La cuenta asociada a la sesión ya no se encuentra activa");
                });

        sesionesActivas.put(token.trim(), new SesionActiva(usuario.getIdUsuario(), ahora));
        return usuario;
    }

    @Override
    public Usuario verificarSesionYRol(String token, RolUsuario... rolesPermitidos) {
        Usuario usuario = verificarSesionActiva(token);
        boolean autorizado = Arrays.asList(rolesPermitidos).contains(usuario.getRol());
        if (!autorizado) {
            throw new ForbiddenOperationException(
                    "El rol " + usuario.getRol() + " no tiene permisos para ejecutar esta operación");
        }
        return usuario;
    }

    @Override
    public SesionResponse obtenerSesionActual(String token) {
        Usuario usuario = verificarSesionActiva(token);
        int timeoutMin = obtenerTimeoutMinutos();
        Instant expiracion = Instant.now(clock).plus(Duration.ofMinutes(timeoutMin));
        return construirSesionResponse(token.trim(), usuario, expiracion);
    }

    @Override
    public void cerrarSesion(String token) {
        verificarSesionActiva(token);
        sesionesActivas.remove(token.trim());
    }

    private int obtenerTimeoutMinutos() {
        int valor = parametroService.obtenerValorEntero(
                ParametroService.CLAVE_TIMEOUT_SESION_MIN,
                TIMEOUT_POR_DEFECTO_MIN);
        return valor > 0 ? valor : TIMEOUT_POR_DEFECTO_MIN;
    }

    private SesionResponse construirSesionResponse(String token, Usuario usuario, Instant expiracion) {
        return new SesionResponse(
                token,
                usuario.getIdUsuario(),
                usuario.getNombreUsuario(),
                usuario.getNombreCompleto(),
                usuario.getRol(),
                usuario.getRol().modulosAutorizados(),
                LocalDateTime.ofInstant(expiracion, clock.getZone())
        );
    }

    private record SesionActiva(Long idUsuario, Instant ultimoAcceso) {
    }
}
