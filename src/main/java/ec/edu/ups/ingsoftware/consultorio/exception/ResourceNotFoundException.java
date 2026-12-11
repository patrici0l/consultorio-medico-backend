package ec.edu.ups.ingsoftware.consultorio.exception;

public class ResourceNotFoundException extends RuntimeException {

    private final String campo;

    public ResourceNotFoundException(String mensaje, String campo) {
        super(mensaje);
        this.campo = campo == null ? "" : campo;
    }

    public String getCampo() {
        return campo;
    }
}
