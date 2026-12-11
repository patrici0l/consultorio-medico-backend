package ec.edu.ups.ingsoftware.consultorio.service;

import ec.edu.ups.ingsoftware.consultorio.dto.LoginRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.SesionResponse;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;

public interface AuthService {

    SesionResponse iniciarSesion(LoginRequest request);

    Usuario verificarSesionActiva(String token);

    Usuario verificarSesionYRol(String token, RolUsuario... rolesPermitidos);

    SesionResponse obtenerSesionActual(String token);

    void cerrarSesion(String token);
}
