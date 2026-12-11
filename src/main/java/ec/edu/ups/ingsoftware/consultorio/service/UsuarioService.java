package ec.edu.ups.ingsoftware.consultorio.service;

import ec.edu.ups.ingsoftware.consultorio.dto.UsuarioActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.UsuarioRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.UsuarioResponse;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import java.util.List;

public interface UsuarioService {

    UsuarioResponse registrarUsuario(UsuarioRegistroRequest request);

    List<UsuarioResponse> listarUsuarios();

    UsuarioResponse obtenerPorId(Long idUsuario);

    UsuarioResponse modificarUsuario(Long idUsuario, UsuarioActualizacionRequest request);

    UsuarioResponse asignarRol(Long idUsuario, RolUsuario rol);

    UsuarioResponse cambiarEstadoActivo(Long idUsuario, boolean activo);

    Usuario obtenerEntidadPorId(Long idUsuario);
}
