package ec.edu.ups.ingsoftware.consultorio.service.impl;

import ec.edu.ups.ingsoftware.consultorio.dto.EstadoSistemaResponse;
import ec.edu.ups.ingsoftware.consultorio.service.EstadoSistemaService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class EstadoSistemaServiceImpl implements EstadoSistemaService {

    @Override
    public EstadoSistemaResponse consultarEstadoActual() {
        return new EstadoSistemaResponse(
                "Sistema de Gestión de Citas para un Consultorio Médico",
                "1.0.0",
                "Arquitectura en 3 Capas (Monolito Modular REST)",
                "OPERATIVO",
                LocalDateTime.now()
        );
    }
}
