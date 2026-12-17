package ec.edu.ups.ingsoftware.consultorio.model.repository;

import ec.edu.ups.ingsoftware.consultorio.model.RecordatorioInterno;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RecordatorioInternoRepository extends JpaRepository<RecordatorioInterno, Long> {

    Optional<RecordatorioInterno> findByCitaIdCita(Long idCita);

    @Query("""
            SELECT r FROM RecordatorioInterno r
            JOIN FETCH r.cita c
            JOIN FETCH c.paciente p
            JOIN FETCH c.medico m
            LEFT JOIN FETCH r.usuarioRevisa ur
            WHERE r.fechaCitaObjetivo = :fechaObjetivo
              AND r.activo = true
            ORDER BY c.horaInicio ASC
            """)
    List<RecordatorioInterno> findActivosPorFechaObjetivo(@Param("fechaObjetivo") LocalDate fechaObjetivo);
}
