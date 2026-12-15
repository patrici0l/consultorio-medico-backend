package ec.edu.ups.ingsoftware.consultorio.service;

import ec.edu.ups.ingsoftware.consultorio.dto.CitaCreacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.DisponibilidadResponse;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import java.time.LocalDate;

public interface CitaService {

    DisponibilidadResponse consultarDisponibilidad(Long idMedico, LocalDate fecha);

    CitaResponse crearCita(CitaCreacionRequest request, Usuario usuarioRegistro);

    CitaResponse obtenerPorId(Long idCita, Usuario usuarioSolicitante);
}
