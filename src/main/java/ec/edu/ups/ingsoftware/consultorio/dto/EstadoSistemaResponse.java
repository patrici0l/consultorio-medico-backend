package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Estado operativo de la arquitectura base del backend")
public record EstadoSistemaResponse(
        @Schema(description = "Nombre oficial del sistema", example = "Sistema de Gestión de Citas para un Consultorio Médico")
        String sistema,

        @Schema(description = "Versión actual del backend", example = "1.0.0")
        String version,

        @Schema(description = "Estilo arquitectónico implementado", example = "Arquitectura en 3 Capas (Monolito Modular REST)")
        String arquitectura,

        @Schema(description = "Estado actual del servicio", example = "OPERATIVO")
        String estado,

        @Schema(description = "Fecha y hora del servidor")
        LocalDateTime fechaServidor
) {
}
