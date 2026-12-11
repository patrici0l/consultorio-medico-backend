package ec.edu.ups.ingsoftware.consultorio.model;

import java.util.List;

public enum RolUsuario {
    ADMINISTRADOR(List.of(
            "USUARIOS",
            "PARAMETROS",
            "MEDICOS",
            "HORARIOS",
            "PACIENTES",
            "AGENDA",
            "CITAS",
            "RECORDATORIOS",
            "REPORTES",
            "BITACORA"
    )),
    RECEPCIONISTA(List.of(
            "PACIENTES",
            "AGENDA",
            "CITAS",
            "RECORDATORIOS",
            "REPORTES"
    )),
    MEDICO(List.of(
            "AGENDA",
            "CITAS",
            "ATENCION_MEDICA"
    ));

    private final List<String> modulos;

    RolUsuario(List<String> modulos) {
        this.modulos = modulos;
    }

    public List<String> modulosAutorizados() {
        return modulos;
    }
}
