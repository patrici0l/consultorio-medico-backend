package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Solicitud para actualizar el valor de un parámetro operativo")
public record ParametroActualizacionRequest(
        @NotBlank(message = "El valor del parámetro es obligatorio")
        @Size(max = 150, message = "El valor del parámetro no puede superar 150 caracteres")
        @Schema(description = "Nuevo valor del parámetro", example = "20")
        String valorParametro
) {
}
