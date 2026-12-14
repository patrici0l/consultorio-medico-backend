package ec.edu.ups.ingsoftware.consultorio.service;

import ec.edu.ups.ingsoftware.consultorio.dto.PacienteActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.PacienteRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.PacienteResponse;
import ec.edu.ups.ingsoftware.consultorio.model.Paciente;
import java.util.List;

public interface PacienteService {

    PacienteResponse registrarPaciente(PacienteRegistroRequest request);

    boolean verificarCedulaDuplicada(String cedula);

    PacienteResponse buscarPorCedula(String cedula);

    PacienteResponse obtenerPorId(Long idPaciente);

    List<PacienteResponse> listarPacientes();

    PacienteResponse actualizarPaciente(Long idPaciente, PacienteActualizacionRequest request);

    Paciente obtenerEntidadPorId(Long idPaciente);

    Paciente obtenerEntidadPorCedula(String cedula);
}
