package ec.edu.ups.ingsoftware.consultorio.controller;

import ec.edu.ups.ingsoftware.consultorio.config.OpenApiConfig;
import ec.edu.ups.ingsoftware.consultorio.dto.LoginRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.SesionResponse;
import ec.edu.ups.ingsoftware.consultorio.response.ResponseRest;
import ec.edu.ups.ingsoftware.consultorio.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "01. Sesiones Consultorio")
public class AuthRestController {

    private final AuthService servicioAuth;

    public AuthRestController(AuthService servicioAuth) {
        this.servicioAuth = servicioAuth;
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar cuenta de consultorio")
    public ResponseEntity<ResponseRest<SesionResponse>> ingresar(@Valid @RequestBody LoginRequest datos) {
        return ResponseEntity.ok(ResponseRest.okItem(servicioAuth.iniciarSesion(datos)));
    }

    @PostMapping("/logout")
    @Operation(summary = "Finalizar sesion activa del usuario")
    public ResponseEntity<ResponseRest<String>> salir(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token
    ) {
        servicioAuth.cerrarSesion(token);
        return ResponseEntity.ok(ResponseRest.okItem("OK"));
    }

    @GetMapping("/sesion")
    @Operation(summary = "Consultar datos de sesion y modulos habilitados")
    public ResponseEntity<ResponseRest<SesionResponse>> verSesion(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token
    ) {
        return ResponseEntity.ok(ResponseRest.okItem(servicioAuth.obtenerSesionActual(token)));
    }
}
