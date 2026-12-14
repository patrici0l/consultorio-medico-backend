package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Datos registrados del paciente")
public record PacienteResponse(
        @Schema(description = "Identificador único del paciente", example = "1")
        Long idPaciente,

        @Schema(description = "Número de cédula", example = "0104567890")
        String cedula,

        @Schema(description = "Nombres completos", example = "María Fernanda Quishpe Loja")
        String nombresCompletos,

        @Schema(description = "Fecha de nacimiento", example = "1996-05-14")
        LocalDate fechaNacimiento,

        @Schema(description = "Teléfono de contacto", example = "0998123456")
        String telefono,

        @Schema(description = "Correo electrónico", example = "mquishpe@correo.ec")
        String correo,

        @Schema(description = "Indica si la ficha está activa", example = "true")
        boolean activo,

        @Schema(description = "Fecha y hora de registro")
        LocalDateTime fechaRegistro
) {
}
