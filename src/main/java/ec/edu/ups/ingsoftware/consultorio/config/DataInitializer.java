package ec.edu.ups.ingsoftware.consultorio.config;

import ec.edu.ups.ingsoftware.consultorio.model.HorarioMedico;
import ec.edu.ups.ingsoftware.consultorio.model.Medico;
import ec.edu.ups.ingsoftware.consultorio.model.ParametroSistema;
import ec.edu.ups.ingsoftware.consultorio.model.RolUsuario;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import ec.edu.ups.ingsoftware.consultorio.model.repository.HorarioMedicoRepository;
import ec.edu.ups.ingsoftware.consultorio.model.repository.MedicoRepository;
import ec.edu.ups.ingsoftware.consultorio.model.repository.ParametroSistemaRepository;
import ec.edu.ups.ingsoftware.consultorio.model.repository.UsuarioRepository;
import ec.edu.ups.ingsoftware.consultorio.service.ParametroService;
import java.time.DayOfWeek;
import java.time.LocalTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ParametroSistemaRepository parametroRepository;
    private final MedicoRepository medicoRepository;
    private final HorarioMedicoRepository horarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedHabilitado;

    public DataInitializer(
            UsuarioRepository usuarioRepository,
            ParametroSistemaRepository parametroRepository,
            MedicoRepository medicoRepository,
            HorarioMedicoRepository horarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${consultorio.seed.habilitado:true}") boolean seedHabilitado
    ) {
        this.usuarioRepository = usuarioRepository;
        this.parametroRepository = parametroRepository;
        this.medicoRepository = medicoRepository;
        this.horarioRepository = horarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedHabilitado = seedHabilitado;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedHabilitado) {
            return;
        }

        Usuario admin = crearUsuarioSiNoExiste(
                "admin",
                "Administrador General",
                "admin@consultorio-ups.edu.ec",
                "Admin2026*",
                RolUsuario.ADMINISTRADOR
        );

        crearUsuarioSiNoExiste(
                "recepcion",
                "Operador de Recepción",
                "recepcion@consultorio-ups.edu.ec",
                "Recep2026*",
                RolUsuario.RECEPCIONISTA
        );

        Usuario medicoUsuario = crearUsuarioSiNoExiste(
                "dr.ortiz",
                "Dr. Mauricio Ortiz",
                "mortiz@consultorio-ups.edu.ec",
                "Medico2026*",
                RolUsuario.MEDICO
        );

        crearMedicoInicialSiNoExiste(medicoUsuario);

        crearParametroSiNoExiste(
                ParametroService.CLAVE_DURACION_BLOQUE_MIN,
                "30",
                "Duración estándar en minutos de cada bloque horario de atención",
                admin
        );
        crearParametroSiNoExiste(
                ParametroService.CLAVE_ANTICIPACION_CANCELACION_HRS,
                "2",
                "Horas mínimas de anticipación para reprogramar o cancelar citas",
                admin
        );
        crearParametroSiNoExiste(
                ParametroService.CLAVE_TIMEOUT_SESION_MIN,
                "15",
                "Minutos máximos de inactividad antes de cerrar la sesión (RNF-02)",
                admin
        );
        crearParametroSiNoExiste(
                ParametroService.CLAVE_ESTADOS_RECORDATORIO,
                "CONFIRMADA,PENDIENTE",
                "Estados incluidos en recordatorios internos del día siguiente (RF-10)",
                admin
        );
        crearParametroSiNoExiste(
                ParametroService.CLAVE_PERMITIR_CIERRE_PENDIENTE,
                "true",
                "Permite registrar atención médica desde estado PENDIENTE (RF-07)",
                admin
        );
    }

    private Usuario crearUsuarioSiNoExiste(
            String nombreUsuario,
            String nombreCompleto,
            String correo,
            String clavePlana,
            RolUsuario rol
    ) {
        return usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario)
                .orElseGet(() -> usuarioRepository.save(new Usuario(
                        nombreUsuario,
                        nombreCompleto,
                        correo,
                        passwordEncoder.encode(clavePlana),
                        rol
                )));
    }

    private void crearMedicoInicialSiNoExiste(Usuario medicoUsuario) {
        Medico medico = medicoRepository.findByUsuarioIdUsuario(medicoUsuario.getIdUsuario())
                .orElseGet(() -> {
                    if (medicoRepository.existsByCodigoRegistroIgnoreCase("MSP-001")) {
                        return null;
                    }
                    return medicoRepository.save(new Medico(
                            medicoUsuario,
                            "MSP-001",
                            medicoUsuario.getNombreCompleto(),
                            "Medicina General"
                    ));
                });

        if (medico != null && horarioRepository.findByMedicoIdMedicoOrderByDiaSemanaAscHoraInicioAsc(medico.getIdMedico()).isEmpty()) {
            for (DayOfWeek dia : new DayOfWeek[] {
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
            }) {
                horarioRepository.save(new HorarioMedico(
                        medico,
                        dia,
                        LocalTime.of(8, 0),
                        LocalTime.of(12, 0),
                        30
                ));
            }
        }
    }

    private void crearParametroSiNoExiste(
            String clave,
            String valor,
            String descripcion,
            Usuario admin
    ) {
        if (!parametroRepository.existsById(clave)) {
            parametroRepository.save(new ParametroSistema(clave, valor, descripcion, admin));
        }
    }
}
