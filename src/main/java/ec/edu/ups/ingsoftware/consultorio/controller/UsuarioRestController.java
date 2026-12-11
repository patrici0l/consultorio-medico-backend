package ec.edu.ups.ingsoftware.consultorio.controller;

import ec.edu.ups.ingsoftware.consultorio.config.OpenApiConfig;
import ec.edu.ups.ingsoftware.consultorio.dto.UsuarioActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.UsuarioRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.UsuarioResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.UsuarioRolRequest;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.response.ResponseRest;
import ec.edu.ups.ingsoftware.consultorio.service.AuthService;
import ec.edu.ups.ingsoftware.consultorio.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "02. Cuentas Internas Consultorio")
public class UsuarioRestController {

    private final UsuarioService servicioUsuarios;
    private final AuthService servicioAuth;

    public UsuarioRestController(UsuarioService servicioUsuarios, AuthService servicioAuth) {
        this.servicioUsuarios = servicioUsuarios;
        this.servicioAuth = servicioAuth;
    }

    @GetMapping
    @Operation(summary = "Listar cuentas del consultorio")
    public ResponseEntity<ResponseRest<UsuarioResponse>> obtenerTodos(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR);
        return ResponseEntity.ok(ResponseRest.ok(servicioUsuarios.listarUsuarios()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar cuenta por identificador")
    public ResponseEntity<ResponseRest<UsuarioResponse>> obtenerUno(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long id
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR);
        return ResponseEntity.ok(ResponseRest.okItem(servicioUsuarios.obtenerPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Crear cuenta de personal")
    public ResponseEntity<ResponseRest<UsuarioResponse>> crearCuenta(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @Valid @RequestBody UsuarioRegistroRequest datos
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR);
        UsuarioResponse creado = servicioUsuarios.registrarUsuario(datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseRest.okItem(creado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cuenta existente")
    public ResponseEntity<ResponseRest<UsuarioResponse>> actualizarCuenta(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long id,
            @Valid @RequestBody UsuarioActualizacionRequest datos
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR);
        return ResponseEntity.ok(ResponseRest.okItem(servicioUsuarios.modificarUsuario(id, datos)));
    }

    @PatchMapping("/{id}/rol")
    @Operation(summary = "Reasignar rol de cuenta")
    public ResponseEntity<ResponseRest<UsuarioResponse>> cambiarRol(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRolRequest datos
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR);
        return ResponseEntity.ok(ResponseRest.okItem(servicioUsuarios.asignarRol(id, datos.rol())));
    }

    @PatchMapping("/{id}/desactivar")
    @Operation(summary = "Inhabilitar cuenta de personal")
    public ResponseEntity<ResponseRest<UsuarioResponse>> inhabilitar(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long id
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR);
        return ResponseEntity.ok(ResponseRest.okItem(servicioUsuarios.cambiarEstadoActivo(id, false)));
    }
}
