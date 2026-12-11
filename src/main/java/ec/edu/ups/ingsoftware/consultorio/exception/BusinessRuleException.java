package ec.edu.ups.ingsoftware.consultorio.exception;

public class BusinessRuleException extends RuntimeException {

    private final String campo;

    public BusinessRuleException(String mensaje) {
        this(mensaje, "");
    }

    public BusinessRuleException(String mensaje, String campo) {
        super(mensaje);
        this.campo = campo == null ? "" : campo;
    }

    public String getCampo() {
        return campo;
    }
}
