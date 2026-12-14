package ec.edu.ups.ingsoftware.consultorio.service;

import ec.edu.ups.ingsoftware.consultorio.dto.BloqueHorarioResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.HorarioActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.HorarioRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.HorarioResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.MedicoRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.MedicoResponse;
import ec.edu.ups.ingsoftware.consultorio.model.Medico;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface AgendaService {

    MedicoResponse registrarMedico(MedicoRegistroRequest request);

    List<MedicoResponse> listarMedicos(boolean soloActivos);

    MedicoResponse obtenerMedicoPorId(Long idMedico);

    Medico obtenerEntidadMedicoPorId(Long idMedico);

    HorarioResponse configurarHorario(Long idMedico, HorarioRegistroRequest request);

    HorarioResponse modificarHorario(Long idHorario, HorarioActualizacionRequest request);

    List<HorarioResponse> listarHorariosPorMedico(Long idMedico);

    boolean validarBloqueAutorizado(Long idMedico, LocalDate fecha, LocalTime horaInicio);

    Optional<LocalTime> calcularHoraFinBloqueAutorizado(Long idMedico, LocalDate fecha, LocalTime horaInicio);

    List<BloqueHorarioResponse> obtenerBloquesAutorizados(Long idMedico, LocalDate fecha);
}
