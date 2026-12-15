package ec.edu.ups.ingsoftware.consultorio.service;

import ec.edu.ups.ingsoftware.consultorio.dto.BitacoraResponse;
import ec.edu.ups.ingsoftware.consultorio.model.EstadoCita;
import ec.edu.ups.ingsoftware.consultorio.model.RegistroBitacora;
import ec.edu.ups.ingsoftware.consultorio.model.Usuario;
import java.util.List;

public interface AuditoriaService {

    RegistroBitacora registrarEvento(
            Long idCita,
            Usuario usuario,
            String accion,
            EstadoCita estadoAnterior,
            EstadoCita estadoNuevo,
            String detalleMotivo
    );

    RegistroBitacora registrarConsulta(
            Usuario usuario,
            String cedulaConsultada,
            Long idCitaReferencia,
            int totalResultados
    );

    List<BitacoraResponse> listarHistorialCita(Long idCita);

    List<BitacoraResponse> listarBitacoraGeneral();
}
