package ec.edu.ups.ingsoftware.consultorio.model.repository;

import ec.edu.ups.ingsoftware.consultorio.model.HorarioMedico;
import java.time.DayOfWeek;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HorarioMedicoRepository extends JpaRepository<HorarioMedico, Long> {

    List<HorarioMedico> findByMedicoIdMedicoOrderByDiaSemanaAscHoraInicioAsc(Long idMedico);

    List<HorarioMedico> findByMedicoIdMedicoAndDiaSemanaAndActivoTrueOrderByHoraInicioAsc(
            Long idMedico,
            DayOfWeek diaSemana
    );
}
