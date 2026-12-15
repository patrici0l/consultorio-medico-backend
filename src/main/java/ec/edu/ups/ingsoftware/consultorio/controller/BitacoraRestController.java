package ec.edu.ups.ingsoftware.consultorio.controller;

import ec.edu.ups.ingsoftware.consultorio.config.OpenApiConfig;
import ec.edu.ups.ingsoftware.consultorio.dto.BitacoraResponse;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.response.ResponseRest;
import ec.edu.ups.ingsoftware.consultorio.service.AuditoriaService;
import ec.edu.ups.ingsoftware.consultorio.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bitacora")
@Tag(name = "08. Bitacora Inmutable Consultorio")
public class BitacoraRestController {

    private final AuditoriaService servicioAuditoria;
    private final AuthService servicioAuth;

    public BitacoraRestController(AuditoriaService servicioAuditoria, AuthService servicioAuth) {
        this.servicioAuditoria = servicioAuditoria;
        this.servicioAuth = servicioAuth;
    }

    @GetMapping
    @Operation(summary = "Listar registros de bitacora general (solo lectura)")
    public ResponseEntity<ResponseRest<BitacoraResponse>> listarGeneral(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR);
        return ResponseEntity.ok(ResponseRest.ok(servicioAuditoria.listarBitacoraGeneral()));
    }

    @GetMapping("/citas/{idCita}")
    @Operation(summary = "Consultar historial inmutable de una cita")
    public ResponseEntity<ResponseRest<BitacoraResponse>> listarPorCita(
            @RequestHeader(name = OpenApiConfig.SESSION_HEADER_NAME, required = false) String token,
            @PathVariable Long idCita
    ) {
        servicioAuth.verificarSesionYRol(token, RolUsuario.ADMINISTRADOR, RolUsuario.RECEPCIONISTA);
        return ResponseEntity.ok(ResponseRest.ok(servicioAuditoria.listarHistorialCita(idCita)));
    }
}
