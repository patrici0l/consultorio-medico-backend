package ec.edu.ups.ingsoftware.consultorio.dto;

import ec.edu.ups.ingsoftware.consultorio.model.Cita;
import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Schema(description = "Detalle completo de una cita médica registrada")
public record CitaResponse(
        @Schema(description = "Identificador único de la cita", example = "1")
        Long idCita,

        @Schema(description = "Identificador del paciente", example = "1")
        Long idPaciente,

        @Schema(description = "Cédula del paciente", example = "0105554433")
        String cedulaPaciente,

        @Schema(description = "Nombre completo del paciente", example = "Lucía Carmen Andrade")
        String nombrePaciente,

        @Schema(description = "Identificador del médico", example = "1")
        Long idMedico,

        @Schema(description = "Nombre completo del médico", example = "Dr. Mauricio Ortiz")
        String nombreMedico,

        @Schema(description = "Especialidad del médico", example = "Medicina General")
        String especialidad,

        @Schema(description = "Fecha de la cita")
        LocalDate fecha,

        @Schema(description = "Hora de inicio")
        LocalTime horaInicio,

        @Schema(description = "Hora de fin")
        LocalTime horaFin,

        @Schema(description = "Estado actual de la cita", example = "PENDIENTE")
        EstadoCita estado,

        @Schema(description = "Motivo de consulta")
        String motivoConsulta,

        @Schema(description = "Motivo del último cambio de estado o reprogramación")
        String motivoUltimoCambio,

        @Schema(description = "Observación médica tras cierre de atención")
        String observacionAtencion,

        @Schema(description = "Usuario que registró inicialmente la cita", example = "recepcion")
        String usuarioRegistro,

        @Schema(description = "Fecha y hora de creación")
        LocalDateTime fechaCreacion,

        @Schema(description = "Fecha y hora de última actualización")
        LocalDateTime fechaActualizacion
) {

    public static CitaResponse fromEntity(Cita cita) {
        return new CitaResponse(
                cita.getIdCita(),
                cita.getPaciente().getIdPaciente(),
                cita.getPaciente().getCedula(),
                cita.getPaciente().getNombresCompletos(),
                cita.getMedico().getIdMedico(),
                cita.getMedico().getNombresCompletos(),
                cita.getMedico().getEspecialidad(),
                cita.getFecha(),
                cita.getHoraInicio(),
                cita.getHoraFin(),
                cita.getEstado(),
                cita.getMotivoConsulta(),
                cita.getMotivoUltimoCambio(),
                cita.getObservacionAtencion(),
                cita.getUsuarioRegistro().getNombreUsuario(),
                cita.getFechaCreacion(),
                cita.getFechaActualizacion()
        );
    }
}
