package ec.edu.ups.ingsoftware.consultorio.controller;

import ec.edu.ups.ingsoftware.consultorio.config.OpenApiConfig;
import ec.edu.ups.ingsoftware.consultorio.dto.AgendaFiltradaResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaAtencionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaCancelarRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaConfirmarRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaCreacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaReprogramarRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaResumenCedulaResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.DisponibilidadResponse;
import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.response.ResponseRest;
import ec.edu.ups.ingsoftware.consultorio.service.AuthService;
import ec.edu.ups.ingsoftware.consultorio.service.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/citas")
@Tag(name = "06. Agenda y Citas Consultorio")
public class CitaAgendaRestController {

    private final CitaService servicioCitas;
    private final AuthService servicioAuth;

    public CitaAgendaRestController(CitaService servicioCitas, AuthService servicioAuth) {
        this.servicioCitas = servicioCitas;
        this.servicioAuth = servicioAuth;
    }

    @GetMapping
    @Operation(summary = "Buscar citas en agenda por fecha, medico y estado")
    public ResponseEntity<ResponseRest<AgendaFiltradaResponse>> buscarAgenda(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) Long idMedico,
            @RequestParam(required = false) EstadoCita estado
    ) {
        Usuario usuario = servicioAuth.verificarSesionActiva(token);
        return ResponseEntity.ok(ResponseRest.okItem(servicioCitas.buscarAgenda(fecha, idMedico, estado, usuario)));
    }

    @GetMapping("/disponibilidad")
    @Operation(summary = "Consultar bloques libres y ocupados de un medico por fecha")
    public ResponseEntity<ResponseRest<DisponibilidadResponse>> disponibilidad(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @RequestParam Long idMedico,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha
    ) {
        servicioAuth.verificarSesionActiva(token);
        return ResponseEntity.ok(ResponseRest.okItem(servicioCitas.consultarDisponibilidad(idMedico, fecha)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar detalle de una cita por id")
    public ResponseEntity<ResponseRest<CitaResponse>> obtenerPorId(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long id
    ) {
        Usuario usuario = servicioAuth.verificarSesionActiva(token);
        return ResponseEntity.ok(ResponseRest.okItem(servicioCitas.obtenerPorId(id, usuario)));
    }

    @PostMapping
    @Operation(summary = "Agendar cita en bloque libre con validacion anti-cruce")
    public ResponseEntity<ResponseRest<CitaResponse>> agendar(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @Valid @RequestBody CitaCreacionRequest datos
    ) {
        Usuario usuario = servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.RECEPCIONISTA);
        CitaResponse creada = servicioCitas.crearCita(datos, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseRest.okItem(creada));
    }

    @PatchMapping("/{id}/confirmar")
    @Operation(summary = "Confirmar cita pendiente dejando motivo")
    public ResponseEntity<ResponseRest<CitaResponse>> confirmar(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long id,
            @Valid @RequestBody CitaConfirmarRequest datos
    ) {
        Usuario usuario = servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.RECEPCIONISTA);
        return ResponseEntity.ok(ResponseRest.okItem(servicioCitas.confirmarCita(id, datos, usuario)));
    }

    @PatchMapping("/{id}/reprogramar")
    @Operation(summary = "Reprogramar cita hacia nuevo bloque libre")
    public ResponseEntity<ResponseRest<CitaResponse>> reprogramar(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long id,
            @Valid @RequestBody CitaReprogramarRequest datos
    ) {
        Usuario usuario = servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.RECEPCIONISTA);
        return ResponseEntity.ok(ResponseRest.okItem(servicioCitas.reprogramarCita(id, datos, usuario)));
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar cita logicamente sin borrar historial")
    public ResponseEntity<ResponseRest<CitaResponse>> cancelar(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long id,
            @Valid @RequestBody CitaCancelarRequest datos
    ) {
        Usuario usuario = servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.RECEPCIONISTA);
        return ResponseEntity.ok(ResponseRest.okItem(servicioCitas.cancelarCita(id, datos, usuario)));
    }

    @PatchMapping("/{id}/atencion")
    @Operation(summary = "Registrar cierre clinico como atendida o no asistio")
    public ResponseEntity<ResponseRest<CitaResponse>> registrarAtencion(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long id,
            @Valid @RequestBody CitaAtencionRequest datos
    ) {
        Usuario usuario = servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.MEDICO);
        return ResponseEntity.ok(ResponseRest.okItem(servicioCitas.registrarAtencion(id, datos, usuario)));
    }

    @GetMapping("/paciente/{cedula}")
    @Operation(summary = "Consultar citas de un paciente por cedula con auditoria")
    public ResponseEntity<ResponseRest<CitaResumenCedulaResponse>> consultarPorCedula(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable String cedula
    ) {
        Usuario usuario = servicioAuth.verificarSesionActiva(token);
        return ResponseEntity.ok(ResponseRest.ok(servicioCitas.consultarCitasPorCedula(cedula, usuario)));
    }
}
