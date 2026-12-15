package ec.edu.ups.ingsoftware.consultorio.dto;

import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalTime;

@Schema(description = "Resumen de cita consultada por cédula según permisos del rol (RNF-03)")
public record CitaResumenCedulaResponse(
        @Schema(description = "Identificador de la cita", example = "1")
        Long idCita,

        @Schema(description = "Cédula del paciente", example = "0105554433")
        String cedulaPaciente,

        @Schema(description = "Nombre del paciente", example = "Lucía Carmen Andrade")
        String nombrePaciente,

        @Schema(description = "Fecha de la cita", example = "2026-12-21")
        LocalDate fecha,

        @Schema(description = "Hora de inicio", example = "08:00")
        LocalTime horaInicio,

        @Schema(description = "Hora de fin", example = "08:30")
        LocalTime horaFin,

        @Schema(description = "Médico asignado", example = "Dr. Mauricio Ortiz")
        String nombreMedico,

        @Schema(description = "Especialidad médica", example = "Medicina General")
        String especialidad,

        @Schema(description = "Estado actual de la cita", example = "ATENDIDA")
        EstadoCita estado,

        @Schema(description = "Observación clínica (visible únicamente para médico asignado o administrador)")
        String observacionAtencion
) {
}
