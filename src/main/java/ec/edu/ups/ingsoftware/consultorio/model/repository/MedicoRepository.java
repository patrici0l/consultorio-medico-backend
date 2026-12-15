package ec.edu.ups.ingsoftware.consultorio.model.repository;

import ec.edu.ups.ingsoftware.consultorio.model.Medico;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    boolean existsByCodigoRegistroIgnoreCase(String codigoRegistro);

    boolean existsByUsuarioIdUsuario(Long idUsuario);

    Optional<Medico> findByUsuarioIdUsuario(Long idUsuario);

    List<Medico> findAllByOrderByNombresCompletosAsc();

    List<Medico> findByActivoTrueOrderByNombresCompletosAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Medico m WHERE m.idMedico = :idMedico")
    Optional<Medico> findByIdForUpdate(@Param("idMedico") Long idMedico);
}
