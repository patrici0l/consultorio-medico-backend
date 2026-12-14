package ec.edu.ups.ingsoftware.consultorio.controller;

import ec.edu.ups.ingsoftware.consultorio.config.OpenApiConfig;
import ec.edu.ups.ingsoftware.consultorio.dto.HorarioActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.HorarioRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.HorarioResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.MedicoRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.MedicoResponse;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.response.ResponseRest;
import ec.edu.ups.ingsoftware.consultorio.service.AgendaService;
import ec.edu.ups.ingsoftware.consultorio.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/medicos")
@Tag(name = "05. Medicos y Horarios Consultorio")
public class MedicoAgendaRestController {

    private final AgendaService servicioAgenda;
    private final AuthService servicioAuth;

    public MedicoAgendaRestController(AgendaService servicioAgenda, AuthService servicioAuth) {
        this.servicioAgenda = servicioAgenda;
        this.servicioAuth = servicioAuth;
    }

    @GetMapping
    @Operation(summary = "Listar medicos del consultorio")
    public ResponseEntity<ResponseRest<MedicoResponse>> listar(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @RequestParam(defaultValue = "true") boolean soloActivos
    ) {
        servicioAuth.verificarSesionActiva(token);
        return ResponseEntity.ok(ResponseRest.ok(servicioAgenda.listarMedicos(soloActivos)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar medico por identificador")
    public ResponseEntity<ResponseRest<MedicoResponse>> obtenerPorId(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long id
    ) {
        servicioAuth.verificarSesionActiva(token);
        return ResponseEntity.ok(ResponseRest.okItem(servicioAgenda.obtenerMedicoPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Registrar medico en el consultorio")
    public ResponseEntity<ResponseRest<MedicoResponse>> registrarMedico(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @Valid @RequestBody MedicoRegistroRequest datos
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR);
        MedicoResponse creado = servicioAgenda.registrarMedico(datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseRest.okItem(creado));
    }

    @GetMapping("/{idMedico}/horarios")
    @Operation(summary = "Listar horarios autorizados de un medico")
    public ResponseEntity<ResponseRest<HorarioResponse>> listarHorarios(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long idMedico
    ) {
        servicioAuth.verificarSesionActiva(token);
        return ResponseEntity.ok(ResponseRest.ok(servicioAgenda.listarHorariosPorMedico(idMedico)));
    }

    @PostMapping("/{idMedico}/horarios")
    @Operation(summary = "Configurar bloque horario de atencion sin solapamientos")
    public ResponseEntity<ResponseRest<HorarioResponse>> configurarHorario(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long idMedico,
            @Valid @RequestBody HorarioRegistroRequest datos
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR);
        HorarioResponse creado = servicioAgenda.configurarHorario(idMedico, datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseRest.okItem(creado));
    }

    @PutMapping("/horarios/{idHorario}")
    @Operation(summary = "Modificar bloque horario existente")
    public ResponseEntity<ResponseRest<HorarioResponse>> modificarHorario(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long idHorario,
            @Valid @RequestBody HorarioActualizacionRequest datos
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR);
        return ResponseEntity.ok(ResponseRest.okItem(servicioAgenda.modificarHorario(idHorario, datos)));
    }
}
