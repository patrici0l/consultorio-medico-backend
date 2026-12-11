package ec.edu.ups.ingsoftware.consultorio.model.repository;

import ec.edu.ups.ingsoftware.consultorio.model.RegistroBitacora;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroBitacoraRepository extends JpaRepository<RegistroBitacora, Long> {

    List<RegistroBitacora> findByIdCitaOrderByFechaEventoAsc(Long idCita);

    List<RegistroBitacora> findAllByOrderByFechaEventoDesc();
}
