package ec.edu.ups.ingsoftware.consultorio.controller;

import ec.edu.ups.ingsoftware.consultorio.config.OpenApiConfig;
import ec.edu.ups.ingsoftware.consultorio.dto.ParametroActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.ParametroResponse;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.response.ResponseRest;
import ec.edu.ups.ingsoftware.consultorio.service.AuthService;
import ec.edu.ups.ingsoftware.consultorio.service.ParametroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/parametros")
@Tag(name = "03. Parametrizacion Consultorio")
public class ParametroRestController {

    private final ParametroService servicioParametros;
    private final AuthService servicioAuth;

    public ParametroRestController(ParametroService servicioParametros, AuthService servicioAuth) {
        this.servicioParametros = servicioParametros;
        this.servicioAuth = servicioAuth;
    }

    @GetMapping
    @Operation(summary = "Listar parametros operativos vigentes")
    public ResponseEntity<ResponseRest<ParametroResponse>> obtenerTodos(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token
    ) {
        servicioAuth.verificarSesionActiva(token);
        return ResponseEntity.ok(ResponseRest.ok(servicioParametros.listarParametros()));
    }

    @GetMapping("/{clave}")
    @Operation(summary = "Consultar parametro por clave")
    public ResponseEntity<ResponseRest<ParametroResponse>> obtenerPorClave(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable String clave
    ) {
        servicioAuth.verificarSesionActiva(token);
        return ResponseEntity.ok(ResponseRest.okItem(servicioParametros.consultarParametro(clave)));
    }

    @PutMapping("/{clave}")
    @Operation(summary = "Modificar parametro operativo del consultorio")
    public ResponseEntity<ResponseRest<ParametroResponse>> modificar(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable String clave,
            @Valid @RequestBody ParametroActualizacionRequest datos
    ) {
        Usuario admin = servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR);
        return ResponseEntity.ok(ResponseRest.okItem(
                servicioParametros.actualizarParametro(clave, datos, admin.getIdUsuario())));
    }
}
