package ec.edu.ups.ingsoftware.consultorio.controller;

import ec.edu.ups.ingsoftware.consultorio.config.OpenApiConfig;
import ec.edu.ups.ingsoftware.consultorio.dto.RecordatorioResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.ReporteCitasResponse;
import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.response.ResponseRest;
import ec.edu.ups.ingsoftware.consultorio.service.AuthService;
import ec.edu.ups.ingsoftware.consultorio.service.RecordatorioService;
import ec.edu.ups.ingsoftware.consultorio.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "07. Recordatorios y Reportes Consultorio")
public class ReporteRecordatorioRestController {

    private final RecordatorioService servicioRecordatorios;
    private final ReporteService servicioReportes;
    private final AuthService servicioAuth;

    public ReporteRecordatorioRestController(
            RecordatorioService servicioRecordatorios,
            ReporteService servicioReportes,
            AuthService servicioAuth
    ) {
        this.servicioRecordatorios = servicioRecordatorios;
        this.servicioReportes = servicioReportes;
        this.servicioAuth = servicioAuth;
    }

    @GetMapping("/recordatorios/dia-siguiente")
    @Operation(summary = "Listar recordatorios internos de citas del dia siguiente")
    public ResponseEntity<ResponseRest<RecordatorioResponse>> listarRecordatoriosDiaSiguiente(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaObjetivo
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.RECEPCIONISTA);
        return ResponseEntity.ok(ResponseRest.ok(servicioRecordatorios.listarRecordatoriosDiaSiguiente(fechaObjetivo)));
    }

    @PatchMapping("/recordatorios/{id}/revisar")
    @Operation(summary = "Marcar recordatorio interno como revisado")
    public ResponseEntity<ResponseRest<RecordatorioResponse>> marcarRevisado(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long id
    ) {
        Usuario usuario = servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.RECEPCIONISTA);
        return ResponseEntity.ok(ResponseRest.okItem(servicioRecordatorios.marcarComoRevisado(id, usuario)));
    }

    @GetMapping("/reportes/citas")
    @Operation(summary = "Generar reporte consolidado de citas por periodo, medico y estado")
    public ResponseEntity<ResponseRest<ReporteCitasResponse>> generarReporteCitas(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(required = false) Long idMedico,
            @RequestParam(required = false) EstadoCita estado
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.RECEPCIONISTA);
        return ResponseEntity.ok(ResponseRest.okItem(
                servicioReportes.generarReporteCitas(fechaInicio, fechaFin, idMedico, estado)
        ));
    }
}
