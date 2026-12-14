package ec.edu.ups.ingsoftware.consultorio.service.impl;

import ec.edu.ups.ingsoftware.consultorio.dto.BloqueHorarioResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.HorarioActualizacionRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.HorarioRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.HorarioResponse;
import ec.edu.ups.ingsoftware.consultorio.dto.MedicoRegistroRequest;
import ec.edu.ups.ingsoftware.consultorio.dto.MedicoResponse;
import ec.edu.ups.ingsoftware.consultorio.exception.BusinessRuleException;
import ec.edu.ups.ingsoftware.consultorio.exception.ConflictException;
import ec.edu.ups.ingsoftware.consultorio.exception.ResourceNotFoundException;
import ec.edu.ups.ingsoftware.consultorio.model.HorarioMedico;
import ec.edu.ups.ingsoftware.consultorio.model.Medico;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.model.repository.HorarioMedicoRepository;
import ec.edu.ups.ingsoftware.consultorio.model.repository.MedicoRepository;
import ec.edu.ups.ingsoftware.consultorio.service.AgendaService;
import ec.edu.ups.ingsoftware.consultorio.service.ParametroService;
import ec.edu.ups.ingsoftware.consultorio.service.UsuarioService;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AgendaServiceImpl implements AgendaService {

    private static final int DURACION_BLOQUE_POR_DEFECTO = 30;

    private final MedicoRepository medicoRepository;
    private final HorarioMedicoRepository horarioRepository;
    private final UsuarioService usuarioService;
    private final ParametroService parametroService;

    public AgendaServiceImpl(
            MedicoRepository medicoRepository,
            HorarioMedicoRepository horarioRepository,
            UsuarioService usuarioService,
            ParametroService parametroService
    ) {
        this.medicoRepository = medicoRepository;
        this.horarioRepository = horarioRepository;
        this.usuarioService = usuarioService;
        this.parametroService = parametroService;
    }

    @Override
    @Transactional
    public MedicoResponse registrarMedico(MedicoRegistroRequest request) {
        String codigoRegistro = request.codigoRegistro().trim();
        if (medicoRepository.existsByCodigoRegistroIgnoreCase(codigoRegistro)) {
            throw new ConflictException(
                    "Ya existe un médico registrado con el código profesional: " + codigoRegistro,
                    "codigoRegistro");
        }

        Usuario usuarioVinculado = resolverUsuarioMedico(request.idUsuario());

        Medico medico = new Medico(
                usuarioVinculado,
                codigoRegistro,
                request.nombresCompletos().trim(),
                request.especialidad().trim()
        );
        return toMedicoResponse(medicoRepository.save(medico));
    }

    @Override
    public List<MedicoResponse> listarMedicos(boolean soloActivos) {
        List<Medico> medicos = soloActivos
                ? medicoRepository.findByActivoTrueOrderByNombresCompletosAsc()
                : medicoRepository.findAllByOrderByNombresCompletosAsc();
        return medicos.stream().map(this::toMedicoResponse).toList();
    }

    @Override
    public MedicoResponse obtenerMedicoPorId(Long idMedico) {
        return toMedicoResponse(obtenerEntidadMedicoPorId(idMedico));
    }

    @Override
    public Medico obtenerEntidadMedicoPorId(Long idMedico) {
        return medicoRepository.findById(idMedico)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Médico no encontrado con id: " + idMedico,
                        "idMedico"));
    }

    @Override
    @Transactional
    public HorarioResponse configurarHorario(Long idMedico, HorarioRegistroRequest request) {
        Medico medico = obtenerEntidadMedicoPorId(idMedico);
        if (!medico.isActivo()) {
            throw new BusinessRuleException(
                    "No se pueden configurar horarios para un médico inactivo",
                    "idMedico");
        }

        int duracionMin = resolverDuracionBloque(request.duracionBloqueMin());
        validarRangoHorario(request.horaInicio(), request.horaFin(), duracionMin);
        validarSinSolapamiento(idMedico, request.diaSemana(), request.horaInicio(), request.horaFin(), null);

        HorarioMedico nuevoHorario = new HorarioMedico(
                medico,
                request.diaSemana(),
                request.horaInicio(),
                request.horaFin(),
                duracionMin
        );
        return toHorarioResponse(horarioRepository.save(nuevoHorario));
    }

    @Override
    @Transactional
    public HorarioResponse modificarHorario(Long idHorario, HorarioActualizacionRequest request) {
        HorarioMedico horario = horarioRepository.findById(idHorario)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Horario médico no encontrado con id: " + idHorario,
                        "idHorario"));

        int duracionMin = resolverDuracionBloque(request.duracionBloqueMin());
        validarRangoHorario(request.horaInicio(), request.horaFin(), duracionMin);

        boolean activo = Boolean.TRUE.equals(request.activo());
        if (activo) {
            validarSinSolapamiento(
                    horario.getMedico().getIdMedico(),
                    request.diaSemana(),
                    request.horaInicio(),
                    request.horaFin(),
                    idHorario
            );
        }

        horario.setDiaSemana(request.diaSemana());
        horario.setHoraInicio(request.horaInicio());
        horario.setHoraFin(request.horaFin());
        horario.setDuracionBloqueMin(duracionMin);
        horario.setActivo(activo);

        return toHorarioResponse(horarioRepository.save(horario));
    }

    @Override
    public List<HorarioResponse> listarHorariosPorMedico(Long idMedico) {
        obtenerEntidadMedicoPorId(idMedico);
        return horarioRepository.findByMedicoIdMedicoOrderByDiaSemanaAscHoraInicioAsc(idMedico)
                .stream()
                .map(this::toHorarioResponse)
                .toList();
    }

    @Override
    public boolean validarBloqueAutorizado(Long idMedico, LocalDate fecha, LocalTime horaInicio) {
        return calcularHoraFinBloqueAutorizado(idMedico, fecha, horaInicio).isPresent();
    }

    @Override
    public Optional<LocalTime> calcularHoraFinBloqueAutorizado(Long idMedico, LocalDate fecha, LocalTime horaInicio) {
        if (idMedico == null || fecha == null || horaInicio == null) {
            return Optional.empty();
        }
        Medico medico = medicoRepository.findById(idMedico).orElse(null);
        if (medico == null || !medico.isActivo()) {
            return Optional.empty();
        }
        List<HorarioMedico> horarios = horarioRepository
                .findByMedicoIdMedicoAndDiaSemanaAndActivoTrueOrderByHoraInicioAsc(idMedico, fecha.getDayOfWeek());
        for (HorarioMedico horario : horarios) {
            if (horario.calcularBloques().contains(horaInicio)) {
                return Optional.of(horaInicio.plusMinutes(horario.getDuracionBloqueMin()));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<BloqueHorarioResponse> obtenerBloquesAutorizados(Long idMedico, LocalDate fecha) {
        Medico medico = obtenerEntidadMedicoPorId(idMedico);
        if (!medico.isActivo() || fecha == null) {
            return List.of();
        }
        List<HorarioMedico> horarios = horarioRepository
                .findByMedicoIdMedicoAndDiaSemanaAndActivoTrueOrderByHoraInicioAsc(idMedico, fecha.getDayOfWeek());
        List<BloqueHorarioResponse> resultado = new ArrayList<>();
        for (HorarioMedico horario : horarios) {
            int duracion = horario.getDuracionBloqueMin();
            for (LocalTime inicio : horario.calcularBloques()) {
                resultado.add(new BloqueHorarioResponse(inicio, inicio.plusMinutes(duracion)));
            }
        }
        return List.copyOf(resultado);
    }

    private Usuario resolverUsuarioMedico(Long idUsuario) {
        if (idUsuario == null) {
            return null;
        }
        Usuario usuario = usuarioService.obtenerEntidadPorId(idUsuario);
        if (!usuario.isActivo()) {
            throw new BusinessRuleException(
                    "El usuario seleccionado no se encuentra activo",
                    "idUsuario");
        }
        if (usuario.getRol() != RolUsuario.MEDICO) {
            throw new BusinessRuleException(
                    "El usuario vinculado al médico debe poseer obligatoriamente el rol MEDICO",
                    "idUsuario");
        }
        if (medicoRepository.existsByUsuarioIdUsuario(idUsuario)) {
            throw new ConflictException(
                    "El usuario ya se encuentra vinculado a otro médico registrado",
                    "idUsuario");
        }
        return usuario;
    }

    private int resolverDuracionBloque(Integer duracionSolicitada) {
        if (duracionSolicitada != null) {
            if (duracionSolicitada <= 0) {
                throw new BusinessRuleException(
                        "La duración del bloque debe ser mayor a 0 minutos",
                        "duracionBloqueMin");
            }
            return duracionSolicitada;
        }
        int configurada = parametroService.obtenerValorEntero(
                ParametroService.CLAVE_DURACION_BLOQUE_MIN,
                DURACION_BLOQUE_POR_DEFECTO);
        return configurada > 0 ? configurada : DURACION_BLOQUE_POR_DEFECTO;
    }

    private void validarRangoHorario(LocalTime horaInicio, LocalTime horaFin, int duracionMin) {
        if (horaInicio == null || horaFin == null || !horaFin.isAfter(horaInicio)) {
            throw new BusinessRuleException(
                    "La hora de fin debe ser estrictamente posterior a la hora de inicio",
                    "horaFin");
        }
        if (horaInicio.plusMinutes(duracionMin).isAfter(horaFin)) {
            throw new BusinessRuleException(
                    "El rango horario debe cubrir al menos un bloque completo de " + duracionMin + " minutos",
                    "horaFin");
        }
    }

    private void validarSinSolapamiento(
            Long idMedico,
            DayOfWeek diaSemana,
            LocalTime horaInicio,
            LocalTime horaFin,
            Long idHorarioExcluido
    ) {
        List<HorarioMedico> existentes = horarioRepository
                .findByMedicoIdMedicoAndDiaSemanaAndActivoTrueOrderByHoraInicioAsc(idMedico, diaSemana);

        for (HorarioMedico existente : existentes) {
            if (idHorarioExcluido != null && idHorarioExcluido.equals(existente.getIdHorario())) {
                continue;
            }
            if (existente.seSolapaCon(diaSemana, horaInicio, horaFin)) {
                throw new ConflictException(
                        "El bloque horario [" + horaInicio + " - " + horaFin + "] para " + diaSemana
                                + " se solapa con el horario existente ["
                                + existente.getHoraInicio() + " - " + existente.getHoraFin() + "]",
                        "horaInicio");
            }
        }
    }

    private MedicoResponse toMedicoResponse(Medico medico) {
        Long idUsr = medico.getUsuario() != null ? medico.getUsuario().getIdUsuario() : null;
        String nomUsr = medico.getUsuario() != null ? medico.getUsuario().getNombreUsuario() : null;
        return new MedicoResponse(
                medico.getIdMedico(),
                idUsr,
                nomUsr,
                medico.getCodigoRegistro(),
                medico.getNombresCompletos(),
                medico.getEspecialidad(),
                medico.isActivo()
        );
    }

    private HorarioResponse toHorarioResponse(HorarioMedico horario) {
        return new HorarioResponse(
                horario.getIdHorario(),
                horario.getMedico().getIdMedico(),
                horario.getDiaSemana(),
                horario.getHoraInicio(),
                horario.getHoraFin(),
                horario.getDuracionBloqueMin(),
                horario.isActivo()
        );
    }
}
