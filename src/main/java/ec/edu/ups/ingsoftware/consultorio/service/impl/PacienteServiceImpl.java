package ec.edu.ups.ingsoftware.consultorio.service.impl;

import ec.edu.ups.ingsoftware.consultorio.dto.PacienteActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.PacienteRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.PacienteResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.exception.ConflictException;
import ec.edu.ups.ingsoftware.consultorio.exception.ResourceNotFoundException;
import ec.edu.ups.ingsoftware.consultorio.model.Paciente;
import ec.edu.ups.ingsoftware.consultorio.model.repository.PacienteRepository;
import ec.edu.ups.ingsoftware.consultorio.service.PacienteService;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PacienteServiceImpl implements PacienteService {

    private final PacienteRepository pacienteRepository;
    private final Clock clock;

    public PacienteServiceImpl(PacienteRepository pacienteRepository, Clock clock) {
        this.pacienteRepository = pacienteRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public PacienteResponse registrarPaciente(PacienteRegistroRequest request) {
        String cedula = normalizarCedula(request.cedula());

        pacienteRepository.findByCedula(cedula).ifPresent(existente -> {
            throw new ConflictException(
                    "Ya existe un paciente registrado con la cédula " + cedula
                            + ": " + existente.getNombresCompletos()
                            + " (ID " + existente.getIdPaciente() + ")",
                    "cedula");
        });

        Paciente paciente = new Paciente(
                cedula,
                request.nombresCompletos().trim(),
                request.fechaNacimiento(),
                request.telefono().trim(),
                request.correo().trim().toLowerCase()
        );
        paciente.setFechaRegistro(LocalDateTime.now(clock));

        return toResponse(pacienteRepository.save(paciente));
    }

    @Override
    public boolean verificarCedulaDuplicada(String cedula) {
        if (cedula == null || cedula.isBlank()) {
            return false;
        }
        return pacienteRepository.existsByCedula(cedula.trim());
    }

    @Override
    public PacienteResponse buscarPorCedula(String cedula) {
        return toResponse(obtenerEntidadPorCedula(cedula));
    }

    @Override
    public PacienteResponse obtenerPorId(Long idPaciente) {
        return toResponse(obtenerEntidadPorId(idPaciente));
    }

    @Override
    public List<PacienteResponse> listarPacientes() {
        return pacienteRepository.findAllByOrderByNombresCompletosAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public PacienteResponse actualizarPaciente(Long idPaciente, PacienteActualizacionRequest request) {
        Paciente paciente = obtenerEntidadPorId(idPaciente);
        paciente.setNombresCompletos(request.nombresCompletos().trim());
        paciente.setFechaNacimiento(request.fechaNacimiento());
        paciente.setTelefono(request.telefono().trim());
        paciente.setCorreo(request.correo().trim().toLowerCase());
        paciente.setActivo(Boolean.TRUE.equals(request.activo()));

        return toResponse(pacienteRepository.save(paciente));
    }

    @Override
    public Paciente obtenerEntidadPorId(Long idPaciente) {
        return pacienteRepository.findById(idPaciente)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Paciente no encontrado con id: " + idPaciente,
                        "idPaciente"));
    }

    @Override
    public Paciente obtenerEntidadPorCedula(String cedula) {
        String cedulaNormalizada = normalizarCedula(cedula);
        return pacienteRepository.findByCedula(cedulaNormalizada)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró un paciente registrado con la cédula: " + cedulaNormalizada,
                        "cedula"));
    }

    private String normalizarCedula(String cedula) {
        String valor = cedula == null ? "" : cedula.trim();
        if (valor.isEmpty()) {
            throw new BusinessRuleException("La cédula del paciente es obligatoria", "cedula");
        }
        return valor;
    }

    private PacienteResponse toResponse(Paciente paciente) {
        return new PacienteResponse(
                paciente.getIdPaciente(),
                paciente.getCedula(),
                paciente.getNombresCompletos(),
                paciente.getFechaNacimiento(),
                paciente.getTelefono(),
                paciente.getCorreo(),
                paciente.isActivo(),
                paciente.getFechaRegistro()
        );
    }
}
