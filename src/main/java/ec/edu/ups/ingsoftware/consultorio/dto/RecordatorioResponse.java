package ec.edu.ups.ingsoftware.consultorio.dto;

import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Schema(description = "Recordatorio interno de cita del día siguiente (RF-10 / DA-04)")
public record RecordatorioResponse(
        @Schema(description = "Identificador del recordatorio", example = "1")
        Long idRecordatorio,

        @Schema(description = "Identificador de la cita asociada", example = "10")
        Long idCita,

        @Schema(description = "Fecha objetivo de la cita")
        LocalDate fechaCitaObjetivo,

        @Schema(description = "Hora de inicio de la cita")
        LocalTime horaInicio,

        @Schema(description = "Hora de fin de la cita")
        LocalTime horaFin,

        @Schema(description = "Estado actual de la cita")
        EstadoCita estadoCita,

        @Schema(description = "Cédula del paciente", example = "0105554433")
        String cedulaPaciente,

        @Schema(description = "Nombre completo del paciente")
        String nombrePaciente,

        @Schema(description = "Nombre completo del médico")
        String nombreMedico,

        @Schema(description = "Especialidad del médico")
        String especialidadMedico,

        @Schema(description = "Mensaje del recordatorio interno")
        String mensaje,

        @Schema(description = "Indica si el aviso ya fue revisado por recepción/administración")
        boolean revisado,

        @Schema(description = "Indica si el recordatorio permanece activo")
        boolean activo,

        @Schema(description = "Usuario que marcó el recordatorio como revisado")
        String usuarioRevisa,

        @Schema(description = "Fecha y hora de revisión")
        LocalDateTime fechaRevision
) {
}
