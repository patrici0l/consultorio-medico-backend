package ec.edu.ups.ingsoftware.consultorio.controller;

import ec.edu.ups.ingsoftware.consultorio.dto.EstadoSistemaResponse;
import ec.edu.ups.ingsoftware.consultorio.response.ResponseRest;
import ec.edu.ups.ingsoftware.consultorio.service.EstadoSistemaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/estado")
@Tag(name = "00. Diagnóstico y Arquitectura Base", description = "Verificación operativa del backend y contrato estándar ResponseRest (Fase 1)")
public class EstadoSistemaRestController {

    private final EstadoSistemaService estadoSistemaService;

    public EstadoSistemaRestController(EstadoSistemaService estadoSistemaService) {
        this.estadoSistemaService = estadoSistemaService;
    }

    @GetMapping
    @Operation(
            summary = "Consultar estado operativo del backend",
            description = "Verifica la disponibilidad del servicio (RNF-04) y retorna el contrato estándar ResponseRest<T> definido en la Figura 1."
    )
    @ApiResponse(responseCode = "200", description = "Servicio operativo")
    public ResponseEntity<ResponseRest<EstadoSistemaResponse>> consultarEstado() {
        EstadoSistemaResponse estado = estadoSistemaService.consultarEstadoActual();
        return ResponseEntity.ok(ResponseRest.okItem(estado));
    }
}
