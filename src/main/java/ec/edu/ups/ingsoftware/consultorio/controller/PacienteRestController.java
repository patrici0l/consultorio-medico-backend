package ec.edu.ups.ingsoftware.consultorio.controller;

import ec.edu.ups.ingsoftware.consultorio.config.OpenApiConfig;
import ec.edu.ups.ingsoftware.consultorio.dto.PacienteActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.PacienteRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.PacienteResponse;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.response.ResponseRest;
import ec.edu.ups.ingsoftware.consultorio.service.AuthService;
import ec.edu.ups.ingsoftware.consultorio.service.PacienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pacientes")
@Tag(name = "04. Pacientes Consultorio")
public class PacienteRestController {

    private final PacienteService servicioPacientes;
    private final AuthService servicioAuth;

    public PacienteRestController(PacienteService servicioPacientes, AuthService servicioAuth) {
        this.servicioPacientes = servicioPacientes;
        this.servicioAuth = servicioAuth;
    }

    @GetMapping
    @Operation(summary = "Listar pacientes registrados")
    public ResponseEntity<ResponseRest<PacienteResponse>> listar(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.RECEPCIONISTA);
        return ResponseEntity.ok(ResponseRest.ok(servicioPacientes.listarPacientes()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar ficha de paciente por id")
    public ResponseEntity<ResponseRest<PacienteResponse>> obtenerPorId(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long id
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.RECEPCIONISTA);
        return ResponseEntity.ok(ResponseRest.okItem(servicioPacientes.obtenerPorId(id)));
    }

    @GetMapping("/cedula/{cedula}")
    @Operation(summary = "Buscar paciente por numero de cedula")
    public ResponseEntity<ResponseRest<PacienteResponse>> buscarPorCedula(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable String cedula
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.RECEPCIONISTA);
        return ResponseEntity.ok(ResponseRest.okItem(servicioPacientes.buscarPorCedula(cedula)));
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo paciente evitando cedula duplicada")
    public ResponseEntity<ResponseRest<PacienteResponse>> registrar(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @Valid @RequestBody PacienteRegistroRequest datos
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.RECEPCIONISTA);
        PacienteResponse creado = servicioPacientes.registrarPaciente(datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseRest.okItem(creado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos de contacto del paciente")
    public ResponseEntity<ResponseRest<PacienteResponse>> actualizar(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long id,
            @Valid @RequestBody PacienteActualizacionRequest datos
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.RECEPCIONISTA);
        return ResponseEntity.ok(ResponseRest.okItem(servicioPacientes.actualizarPaciente(id, datos)));
    }
}
