package ec.edu.ups.ingsoftware.consultorio.exception;

public class ForbiddenOperationException extends RuntimeException {

    public ForbiddenOperationException(String mensaje) {
        super(mensaje);
    }
}
