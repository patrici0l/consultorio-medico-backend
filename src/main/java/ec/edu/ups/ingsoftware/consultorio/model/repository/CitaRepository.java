package ec.edu.ups.ingsoftware.consultorio.model.repository;

import ec.edu.ups.ingsoftware.consultorio.model.Cita;
import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByMedicoIdMedicoAndFechaAndEstadoNotOrderByHoraInicioAsc(
            Long idMedico,
            LocalDate fecha,
            EstadoCita estadoExcluido
    );

    List<Cita> findByPacienteCedulaOrderByFechaDescHoraInicioDesc(String cedula);

    List<Cita> findByPacienteCedulaAndMedicoIdMedicoOrderByFechaDescHoraInicioDesc(
            String cedula,
            Long idMedico
    );

    @Query("""
            SELECT c FROM Cita c
            JOIN FETCH c.paciente p
            JOIN FETCH c.medico m
            JOIN FETCH c.usuarioRegistro u
            WHERE (:fecha IS NULL OR c.fecha = :fecha)
              AND (:idMedico IS NULL OR m.idMedico = :idMedico)
              AND (:estado IS NULL OR c.estado = :estado)
            ORDER BY c.fecha ASC, c.horaInicio ASC
            """)
    List<Cita> buscarAgendaFiltrada(
            @Param("fecha") LocalDate fecha,
            @Param("idMedico") Long idMedico,
            @Param("estado") EstadoCita estado
    );

    @Query("""
            SELECT c FROM Cita c
            JOIN FETCH c.paciente p
            JOIN FETCH c.medico m
            JOIN FETCH c.usuarioRegistro u
            WHERE c.fecha BETWEEN :fechaInicio AND :fechaFin
              AND (:idMedico IS NULL OR m.idMedico = :idMedico)
              AND (:estado IS NULL OR c.estado = :estado)
            ORDER BY c.fecha ASC, c.horaInicio ASC
            """)
    List<Cita> buscarParaReporte(
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin,
            @Param("idMedico") Long idMedico,
            @Param("estado") EstadoCita estado
    );

    @Query("""
            SELECT c FROM Cita c
            JOIN FETCH c.paciente p
            JOIN FETCH c.medico m
            WHERE c.fecha = :fechaObjetivo
              AND c.estado IN :estados
            ORDER BY c.horaInicio ASC
            """)
    List<Cita> findByFechaAndEstadoInOrderByHoraInicioAsc(
            @Param("fechaObjetivo") LocalDate fechaObjetivo,
            @Param("estados") List<EstadoCita> estados
    );
}
