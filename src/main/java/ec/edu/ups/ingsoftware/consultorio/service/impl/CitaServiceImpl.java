package ec.edu.ups.ingsoftware.consultorio.service.impl;

import ec.edu.ups.ingsoftware.consultorio.dto.AgendaFiltradaResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.BloqueDisponibilidadResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.BloqueHorarioResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaAtencionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaCancelarRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaConfirmarRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaCreacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaReprogramarRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.CitaResumenCedulaResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.DisponibilidadResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.exception.ConflictException;
import ec.edu.ups.ingsoftware.consultorio.exception.ForbiddenOperationException;
import ec.edu.ups.ingsoftware.consultorio.exception.ResourceNotFoundException;
import ec.edu.ups.ingsoftware.consultorio.model.Cita;
import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import ec.edu.ups.ingsoftware.consultorio.model.Medico;
import ec.edu.ups.ingsoftware.consultorio.model.Paciente;
import ec.edu.ups.ingsoftware.consultorio.model.RecordatorioInterno;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.model.repository.CitaRepository;
import ec.edu.ups.ingsoftware.consultorio.model.repository.MedicoRepository;
import ec.edu.ups.ingsoftware.consultorio.model.repository.RecordatorioInternoRepository;
import ec.edu.ups.ingsoftware.consultorio.service.AgendaService;
import ec.edu.ups.ingsoftware.consultorio.service.AuditoriaService;
import ec.edu.ups.ingsoftware.consultorio.service.CitaService;
import ec.edu.ups.ingsoftware.consultorio.service.PacienteService;
import ec.edu.ups.ingsoftware.consultorio.service.ParametroService;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CitaServiceImpl implements CitaService {

    private final CitaRepository citaRepository;
    private final MedicoRepository medicoRepository;
    private final RecordatorioInternoRepository recordatorioRepository;
    private final PacienteService pacienteService;
    private final AgendaService agendaService;
    private final AuditoriaService auditoriaService;
    private final ParametroService parametroService;
    private final Clock clock;

    public CitaServiceImpl(
            CitaRepository citaRepository,
            MedicoRepository medicoRepository,
            RecordatorioInternoRepository recordatorioRepository,
            PacienteService pacienteService,
            AgendaService agendaService,
            AuditoriaService auditoriaService,
            ParametroService parametroService,
            Clock clock
    ) {
        this.citaRepository = citaRepository;
        this.medicoRepository = medicoRepository;
        this.recordatorioRepository = recordatorioRepository;
        this.pacienteService = pacienteService;
        this.agendaService = agendaService;
        this.auditoriaService = auditoriaService;
        this.parametroService = parametroService;
        this.clock = clock;
    }

    @Override
    public DisponibilidadResponse consultarDisponibilidad(Long idMedico, LocalDate fecha) {
        if (fecha == null) {
            throw new BusinessRuleException("La fecha para consultar disponibilidad es obligatoria", "fecha");
        }
        Medico medico = agendaService.obtenerEntidadMedicoPorId(idMedico);
        List<BloqueHorarioResponse> autorizados = agendaService.obtenerBloquesAutorizados(idMedico, fecha);
        List<Cita> citasActivas = citaRepository.findByMedicoIdMedicoAndFechaAndEstadoNotOrderByHoraInicioAsc(
                idMedico,
                fecha,
                EstadoCita.CANCELADA
        );

        List<BloqueDisponibilidadResponse> bloques = new ArrayList<>();
        int libres = 0;
        int ocupados = 0;

        for (BloqueHorarioResponse bloque : autorizados) {
            boolean ocupado = hayCruceConLista(citasActivas, bloque.horaInicio(), bloque.horaFin(), null);
            if (ocupado) {
                ocupados++;
                bloques.add(new BloqueDisponibilidadResponse(bloque.horaInicio(), bloque.horaFin(), false, "OCUPADO"));
            } else {
                libres++;
                bloques.add(new BloqueDisponibilidadResponse(bloque.horaInicio(), bloque.horaFin(), true, "LIBRE"));
            }
        }

        return new DisponibilidadResponse(
                medico.getIdMedico(),
                medico.getNombresCompletos(),
                medico.getEspecialidad(),
                fecha,
                libres,
                ocupados,
                List.copyOf(bloques)
        );
    }

    @Override
    @Transactional
    public CitaResponse crearCita(CitaCreacionRequest request, Usuario usuarioRegistro) {
        LocalDateTime ahora = LocalDateTime.now(clock);
        LocalDateTime instanteSolicitado = LocalDateTime.of(request.fecha(), request.horaInicio());
        if (instanteSolicitado.isBefore(ahora)) {
            throw new BusinessRuleException("No se puede agendar una cita en una fecha u hora pasada", "fecha");
        }

        Paciente paciente = pacienteService.obtenerEntidadPorId(request.idPaciente());
        if (!paciente.isActivo()) {
            throw new BusinessRuleException("El paciente seleccionado no se encuentra activo", "idPaciente");
        }

        Medico medico = medicoRepository.findByIdForUpdate(request.idMedico())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Médico no encontrado con id: " + request.idMedico(),
                        "idMedico"));
        if (!medico.isActivo()) {
            throw new BusinessRuleException("El médico seleccionado no se encuentra activo", "idMedico");
        }

        LocalTime horaFin = validarBloqueYDisponibilidad(
                medico.getIdMedico(),
                request.fecha(),
                request.horaInicio(),
                null
        );

        Cita nuevaCita = new Cita(
                paciente,
                medico,
                usuarioRegistro,
                request.fecha(),
                request.horaInicio(),
                horaFin,
                request.motivoConsulta().trim(),
                ahora
        );

        Cita guardada = citaRepository.save(nuevaCita);
        sincronizarRecordatorio(guardada);

        auditoriaService.registrarEvento(
                guardada.getIdCita(),
                usuarioRegistro,
                "CREACION",
                null,
                EstadoCita.PENDIENTE,
                "Cita agendada: " + guardada.getMotivoConsulta()
        );

        return toResponse(guardada);
    }

    @Override
    public CitaResponse obtenerPorId(Long idCita, Usuario usuarioSolicitante) {
        Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con id: " + idCita, "idCita"));

        if (usuarioSolicitante.getRol() == RolUsuario.MEDICO) {
            boolean esPropia = cita.getMedico().getUsuario() != null
                    && cita.getMedico().getUsuario().getIdUsuario().equals(usuarioSolicitante.getIdUsuario());
            if (!esPropia) {
                throw new ForbiddenOperationException("Solo puede consultar citas asignadas a su agenda médica");
            }
        }
        return toResponse(cita);
    }

    @Override
    @Transactional
    public CitaResponse confirmarCita(Long idCita, CitaConfirmarRequest request, Usuario usuario) {
        Cita cita = obtenerEntidadCita(idCita);
        if (cita.getEstado() != EstadoCita.PENDIENTE) {
            throw new BusinessRuleException(
                    "Solo se pueden confirmar citas en estado PENDIENTE (estado actual: " + cita.getEstado() + ")",
                    "estado");
        }
        String motivo = request.motivo().trim();
        cita.confirmar(motivo, LocalDateTime.now(clock));
        Cita actualizada = citaRepository.save(cita);
        sincronizarRecordatorio(actualizada);

        auditoriaService.registrarEvento(
                actualizada.getIdCita(),
                usuario,
                "CONFIRMACION",
                EstadoCita.PENDIENTE,
                EstadoCita.CONFIRMADA,
                motivo
        );
        return toResponse(actualizada);
    }

    @Override
    @Transactional
    public CitaResponse reprogramarCita(Long idCita, CitaReprogramarRequest request, Usuario usuario) {
        Cita cita = obtenerEntidadCita(idCita);
        validarEstadoModificable(cita, "reprogramar");
        parametroService.validarAnticipacion(cita.getFecha(), cita.getHoraInicio());

        LocalDateTime ahora = LocalDateTime.now(clock);
        LocalDateTime nuevoInstante = LocalDateTime.of(request.nuevaFecha(), request.nuevaHoraInicio());
        if (nuevoInstante.isBefore(ahora)) {
            throw new BusinessRuleException("No se puede reprogramar una cita hacia una fecha u hora pasada", "nuevaFecha");
        }

        Long idMedico = cita.getMedico().getIdMedico();
        medicoRepository.findByIdForUpdate(idMedico);

        LocalTime nuevaHoraFin = validarBloqueYDisponibilidad(
                idMedico,
                request.nuevaFecha(),
                request.nuevaHoraInicio(),
                cita.getIdCita()
        );

        EstadoCita estadoActual = cita.getEstado();
        String detalleAnterior = cita.getFecha() + " " + cita.getHoraInicio();
        String motivo = request.motivo().trim();

        cita.reprogramar(request.nuevaFecha(), request.nuevaHoraInicio(), nuevaHoraFin, motivo, ahora);
        Cita actualizada = citaRepository.save(cita);
        sincronizarRecordatorio(actualizada);

        auditoriaService.registrarEvento(
                actualizada.getIdCita(),
                usuario,
                "REPROGRAMACION",
                estadoActual,
                estadoActual,
                motivo + " (" + detalleAnterior + " -> " + request.nuevaFecha() + " " + request.nuevaHoraInicio() + ")"
        );
        return toResponse(actualizada);
    }

    @Override
    @Transactional
    public CitaResponse cancelarCita(Long idCita, CitaCancelarRequest request, Usuario usuario) {
        Cita cita = obtenerEntidadCita(idCita);
        validarEstadoModificable(cita, "cancelar");
        parametroService.validarAnticipacion(cita.getFecha(), cita.getHoraInicio());

        EstadoCita estadoAnterior = cita.getEstado();
        String motivo = request.motivo().trim();
        cita.cancelar(motivo, LocalDateTime.now(clock));
        Cita actualizada = citaRepository.save(cita);
        sincronizarRecordatorio(actualizada);

        auditoriaService.registrarEvento(
                actualizada.getIdCita(),
                usuario,
                "CANCELACION",
                estadoAnterior,
                EstadoCita.CANCELADA,
                motivo
        );
        return toResponse(actualizada);
    }

    @Override
    @Transactional
    public CitaResponse registrarAtencion(Long idCita, CitaAtencionRequest request, Usuario usuario) {
        Cita cita = obtenerEntidadCita(idCita);
        validarPermisoCierreMedico(cita, usuario);
        validarEstadoParaCierreClinico(cita);

        EstadoCita estadoFinal = request.estadoFinal();
        if (estadoFinal != EstadoCita.ATENDIDA && estadoFinal != EstadoCita.NO_ASISTIO) {
            throw new BusinessRuleException(
                    "El cierre de atención solo admite los estados ATENDIDA o NO_ASISTIO",
                    "estadoFinal");
        }

        EstadoCita estadoAnterior = cita.getEstado();
        String observacion = request.observacion().trim();
        LocalDateTime ahora = LocalDateTime.now(clock);

        if (estadoFinal == EstadoCita.ATENDIDA) {
            cita.marcarAtendida(observacion, ahora);
        } else {
            cita.marcarNoAsistio(observacion, ahora);
        }

        Cita actualizada = citaRepository.save(cita);
        sincronizarRecordatorio(actualizada);

        auditoriaService.registrarEvento(
                actualizada.getIdCita(),
                usuario,
                "CIERRE_ATENCION",
                estadoAnterior,
                estadoFinal,
                observacion
        );
        return toResponse(actualizada);
    }

    @Override
    public AgendaFiltradaResponse buscarAgenda(
            LocalDate fecha,
            Long idMedico,
            EstadoCita estado,
            Usuario usuarioSolicitante
    ) {
        Long idMedicoEfectivo = resolverFiltroMedico(idMedico, usuarioSolicitante);
        List<CitaResponse> citas = citaRepository.buscarAgendaFiltrada(fecha, idMedicoEfectivo, estado)
                .stream()
                .map(CitaResponse::fromEntity)
                .toList();
        return new AgendaFiltradaResponse(fecha, idMedicoEfectivo, estado, citas.size(), citas);
    }

    private Long resolverFiltroMedico(Long idMedico, Usuario usuarioSolicitante) {
        if (usuarioSolicitante.getRol() == RolUsuario.MEDICO) {
            Medico medico = medicoRepository.findByUsuarioIdUsuario(usuarioSolicitante.getIdUsuario())
                    .orElseThrow(() -> new ForbiddenOperationException(
                            "El usuario médico no tiene un perfil profesional asociado"));
            if (idMedico != null && !idMedico.equals(medico.getIdMedico())) {
                throw new ForbiddenOperationException(
                        "Solo puede consultar la agenda correspondiente a su perfil médico");
            }
            return medico.getIdMedico();
        }
        if (idMedico != null) {
            agendaService.obtenerEntidadMedicoPorId(idMedico);
        }
        return idMedico;
    }

    @Override
    @Transactional
    public List<CitaResumenCedulaResponse> consultarCitasPorCedula(String cedula, Usuario usuarioSolicitante) {
        Paciente paciente = pacienteService.obtenerEntidadPorCedula(cedula);
        List<Cita> citas;
        if (usuarioSolicitante.getRol() == RolUsuario.MEDICO) {
            Medico medico = medicoRepository.findByUsuarioIdUsuario(usuarioSolicitante.getIdUsuario())
                    .orElseThrow(() -> new ForbiddenOperationException(
                            "El usuario médico no tiene un perfil profesional asociado"));
            citas = citaRepository.findByPacienteCedulaAndMedicoIdMedicoOrderByFechaDescHoraInicioDesc(
                    paciente.getCedula(),
                    medico.getIdMedico()
            );
        } else {
            citas = citaRepository.findByPacienteCedulaOrderByFechaDescHoraInicioDesc(paciente.getCedula());
        }

        boolean verObservacionClinica = usuarioSolicitante.getRol() == RolUsuario.ADMINISTRADOR
                || usuarioSolicitante.getRol() == RolUsuario.MEDICO;

        Long idCitaReferencia = citas.isEmpty() ? null : citas.get(0).getIdCita();
        auditoriaService.registrarConsulta(
                usuarioSolicitante,
                paciente.getCedula(),
                idCitaReferencia,
                citas.size()
        );

        return citas.stream()
                .map(c -> new CitaResumenCedulaResponse(
                        c.getIdCita(),
                        paciente.getCedula(),
                        paciente.getNombresCompletos(),
                        c.getFecha(),
                        c.getHoraInicio(),
                        c.getHoraFin(),
                        c.getMedico().getNombresCompletos(),
                        c.getMedico().getEspecialidad(),
                        c.getEstado(),
                        verObservacionClinica ? c.getObservacionAtencion() : null
                ))
                .toList();
    }

    protected Cita obtenerEntidadCita(Long idCita) {
        return citaRepository.findById(idCita)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con id: " + idCita, "idCita"));
    }

    private void validarEstadoModificable(Cita cita, String operacion) {
        if (cita.getEstado() != EstadoCita.PENDIENTE && cita.getEstado() != EstadoCita.CONFIRMADA) {
            throw new BusinessRuleException(
                    "No se puede " + operacion + " una cita en estado " + cita.getEstado(),
                    "estado");
        }
    }

    private void validarPermisoCierreMedico(Cita cita, Usuario usuario) {
        if (usuario.getRol() == RolUsuario.ADMINISTRADOR) {
            return;
        }
        if (usuario.getRol() != RolUsuario.MEDICO) {
            throw new ForbiddenOperationException("Solo el médico asignado o un administrador puede cerrar la atención");
        }
        Usuario usuarioMedicoCita = cita.getMedico().getUsuario();
        if (usuarioMedicoCita == null || !usuarioMedicoCita.getIdUsuario().equals(usuario.getIdUsuario())) {
            throw new ForbiddenOperationException("No puede registrar atención sobre citas asignadas a otro médico");
        }
    }

    private void validarEstadoParaCierreClinico(Cita cita) {
        if (cita.getEstado() == EstadoCita.CONFIRMADA) {
            return;
        }
        boolean permitirDesdePendiente = parametroService.obtenerValorBooleano(
                ParametroService.CLAVE_PERMITIR_CIERRE_PENDIENTE,
                true
        );
        if (cita.getEstado() == EstadoCita.PENDIENTE && permitirDesdePendiente) {
            return;
        }
        throw new BusinessRuleException(
                "No se puede cerrar atención para una cita en estado " + cita.getEstado(),
                "estado");
    }

    protected LocalTime validarBloqueYDisponibilidad(
            Long idMedico,
            LocalDate fecha,
            LocalTime horaInicio,
            Long idCitaExcluida
    ) {
        LocalTime horaFin = agendaService.calcularHoraFinBloqueAutorizado(idMedico, fecha, horaInicio)
                .orElseThrow(() -> new BusinessRuleException(
                        "La fecha y hora seleccionadas no corresponden a un bloque autorizado del médico",
                        "horaInicio"));

        List<Cita> citasActivas = citaRepository.findByMedicoIdMedicoAndFechaAndEstadoNotOrderByHoraInicioAsc(
                idMedico,
                fecha,
                EstadoCita.CANCELADA
        );

        if (hayCruceConLista(citasActivas, horaInicio, horaFin, idCitaExcluida)) {
            throw new ConflictException(
                    "El médico ya tiene una cita asignada en el bloque [" + horaInicio + " - " + horaFin + "] el " + fecha,
                    "horaInicio");
        }
        return horaFin;
    }

    private boolean hayCruceConLista(
            List<Cita> citasActivas,
            LocalTime inicio,
            LocalTime fin,
            Long idCitaExcluida
    ) {
        for (Cita existente : citasActivas) {
            if (idCitaExcluida != null && idCitaExcluida.equals(existente.getIdCita())) {
                continue;
            }
            if (existente.getHoraInicio().isBefore(fin) && inicio.isBefore(existente.getHoraFin())) {
                return true;
            }
        }
        return false;
    }

    protected void sincronizarRecordatorio(Cita cita) {
        String mensaje = "Recordatorio de cita para " + cita.getPaciente().getNombresCompletos()
                + " con " + cita.getMedico().getNombresCompletos()
                + " a las " + cita.getHoraInicio();

        RecordatorioInterno recordatorio = recordatorioRepository.findByCitaIdCita(cita.getIdCita())
                .orElseGet(() -> new RecordatorioInterno(cita, cita.getFecha(), mensaje));

        if (cita.getEstado() == EstadoCita.CANCELADA
                || cita.getEstado() == EstadoCita.ATENDIDA
                || cita.getEstado() == EstadoCita.NO_ASISTIO) {
            recordatorio.desactivarAviso();
        } else {
            recordatorio.actualizarPorReprogramacion(cita.getFecha(), mensaje);
        }
        recordatorioRepository.save(recordatorio);
    }

    protected CitaResponse toResponse(Cita cita) {
        return CitaResponse.fromEntity(cita);
    }
}
