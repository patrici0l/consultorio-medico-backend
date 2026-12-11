package ec.edu.ups.ingsoftware.consultorio.service.impl;

import ec.edu.ups.ingsoftware.consultorio.dto.UsuarioActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.UsuarioRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.UsuarioResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.ConflictException;
import ec.edu.ups.ingsoftware.consultorio.exception.ResourceNotFoundException;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.model.repository.UsuarioRepository;
import ec.edu.ups.ingsoftware.consultorio.service.UsuarioService;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UsuarioResponse registrarUsuario(UsuarioRegistroRequest request) {
        String nombreUsuario = request.nombreUsuario().trim();
        String correo = request.correo().trim();

        if (usuarioRepository.existsByNombreUsuarioIgnoreCase(nombreUsuario)) {
            throw new ConflictException(
                    "Ya existe una cuenta registrada con el nombre de usuario: " + nombreUsuario,
                    "nombreUsuario");
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictException(
                    "Ya existe una cuenta registrada con el correo: " + correo,
                    "correo");
        }

        Usuario usuario = new Usuario(
                nombreUsuario,
                request.nombreCompleto().trim(),
                correo,
                passwordEncoder.encode(request.clave()),
                request.rol()
        );
        return toResponse(usuarioRepository.save(usuario));
    }

    @Override
    public List<UsuarioResponse> listarUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public UsuarioResponse obtenerPorId(Long idUsuario) {
        return toResponse(obtenerEntidadPorId(idUsuario));
    }

    @Override
    @Transactional
    public UsuarioResponse modificarUsuario(Long idUsuario, UsuarioActualizacionRequest request) {
        Usuario usuario = obtenerEntidadPorId(idUsuario);
        String nuevoCorreo = request.correo().trim();

        usuarioRepository.findByCorreoIgnoreCase(nuevoCorreo)
                .filter(existente -> !existente.getIdUsuario().equals(idUsuario))
                .ifPresent(existente -> {
                    throw new ConflictException(
                            "Ya existe otra cuenta registrada con el correo: " + nuevoCorreo,
                            "correo");
                });

        usuario.setNombreCompleto(request.nombreCompleto().trim());
        usuario.setCorreo(nuevoCorreo);
        usuario.setRol(request.rol());
        usuario.setActivo(Boolean.TRUE.equals(request.activo()));
        return toResponse(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse asignarRol(Long idUsuario, RolUsuario rol) {
        Usuario usuario = obtenerEntidadPorId(idUsuario);
        usuario.setRol(rol);
        return toResponse(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse cambiarEstadoActivo(Long idUsuario, boolean activo) {
        Usuario usuario = obtenerEntidadPorId(idUsuario);
        usuario.setActivo(activo);
        return toResponse(usuarioRepository.save(usuario));
    }

    @Override
    public Usuario obtenerEntidadPorId(Long idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario no encontrado con id: " + idUsuario,
                        "idUsuario"));
    }

    private UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getIdUsuario(),
                usuario.getNombreUsuario(),
                usuario.getNombreCompleto(),
                usuario.getCorreo(),
                usuario.getRol(),
                usuario.isActivo(),
                usuario.getFechaCreacion()
        );
    }
}
