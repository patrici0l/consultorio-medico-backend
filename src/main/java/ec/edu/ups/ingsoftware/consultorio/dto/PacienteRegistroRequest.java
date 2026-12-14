package ec.edu.ups.ingsoftware.consultorio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Schema(description = "Datos obligatorios para registrar un paciente en el consultorio")
public record PacienteRegistroRequest(
        @NotBlank(message = "La cédula del paciente es obligatoria")
        @Pattern(regexp = "^\\d{10}$", message = "La cédula debe contener exactamente 10 dígitos numéricos")
        @Schema(description = "Número de cédula único de 10 dígitos", example = "0104567890")
        String cedula,

        @NotBlank(message = "Los nombres completos del paciente son obligatorios")
        @Size(max = 140, message = "Los nombres completos no pueden superar 140 caracteres")
        @Schema(description = "Nombres y apellidos completos", example = "María Fernanda Quishpe Loja")
        String nombresCompletos,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser anterior a la fecha actual")
        @Schema(description = "Fecha de nacimiento (AAAA-MM-DD)", example = "1996-05-14")
        LocalDate fechaNacimiento,

        @NotBlank(message = "El teléfono de contacto es obligatorio")
        @Size(min = 7, max = 25, message = "El teléfono debe tener entre 7 y 25 caracteres")
        @Schema(description = "Teléfono celular o convencional", example = "0998123456")
        String telefono,

        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "El correo electrónico no tiene un formato válido")
        @Size(max = 120, message = "El correo no puede superar 120 caracteres")
        @Schema(description = "Correo electrónico del paciente", example = "mquishpe@correo.ec")
        String correo
) {
}
