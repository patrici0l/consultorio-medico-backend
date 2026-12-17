package ec.edu.ups.ingsoftware.consultorio.service;

import ec.edu.ups.ingsoftware.consultorio.dto.RecordatorioResponse;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import java.time.LocalDate;
import java.util.List;

public interface RecordatorioService {

    List<RecordatorioResponse> listarRecordatoriosDiaSiguiente(LocalDate fechaObjetivo);

    RecordatorioResponse marcarComoRevisado(Long idRecordatorio, Usuario usuarioRevisa);
}
