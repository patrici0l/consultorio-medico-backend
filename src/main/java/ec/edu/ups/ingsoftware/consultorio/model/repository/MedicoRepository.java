package ec.edu.ups.ingsoftware.consultorio.model.repository;

import ec.edu.ups.ingsoftware.consultorio.model.Medico;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    boolean existsByCodigoRegistroIgnoreCase(String codigoRegistro);

    boolean existsByUsuarioIdUsuario(Long idUsuario);

    Optional<Medico> findByUsuarioIdUsuario(Long idUsuario);

    List<Medico> findAllByOrderByNombresCompletosAsc();

    List<Medico> findByActivoTrueOrderByNombresCompletosAsc();
}
