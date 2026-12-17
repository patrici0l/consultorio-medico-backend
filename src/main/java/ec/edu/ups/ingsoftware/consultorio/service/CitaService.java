package ec.edu.ups.ingsoftware.consultorio.service;

import ec.edu.ups.ingsoftware.consultorio.dto.AgendaFiltradaResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaAtencionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaCancelarRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaConfirmarRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaCreacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaReprogramarRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaResumenCedulaResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.DisponibilidadResponse;
import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import java.time.LocalDate;
import java.util.List;

public interface CitaService {

    DisponibilidadResponse consultarDisponibilidad(Long idMedico, LocalDate fecha);

    CitaResponse crearCita(CitaCreacionRequest request, Usuario usuarioRegistro);

    CitaResponse obtenerPorId(Long idCita, Usuario usuarioSolicitante);

    CitaResponse confirmarCita(Long idCita, CitaConfirmarRequest request, Usuario usuario);

    CitaResponse reprogramarCita(Long idCita, CitaReprogramarRequest request, Usuario usuario);

    CitaResponse cancelarCita(Long idCita, CitaCancelarRequest request, Usuario usuario);

    CitaResponse registrarAtencion(Long idCita, CitaAtencionRequest request, Usuario usuario);

    AgendaFiltradaResponse buscarAgenda(LocalDate fecha, Long idMedico, EstadoCita estado, Usuario usuarioSolicitante);

    List<CitaResumenCedulaResponse> consultarCitasPorCedula(String cedula, Usuario usuarioSolicitante);
}
