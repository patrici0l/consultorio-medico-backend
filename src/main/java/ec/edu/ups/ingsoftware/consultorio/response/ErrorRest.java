package ec.edu.ups.ingsoftware.consultorio.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Detalle estructurado de un error de validación o regla de negocio (Figura 1 - T02.03)")
public class ErrorRest {

    @Schema(description = "Código numérico HTTP o de dominio asociado al error", example = "400")
    private int codigo;

    @Schema(description = "Mensaje claro y comprensible para el cliente sin filtrar trazas internas", example = "La cédula es obligatoria")
    private String mensaje;

    @Schema(description = "Nombre del campo o recurso afectado", example = "cedula")
    private String campo;

    public ErrorRest() {
    }

    public ErrorRest(int codigo, String mensaje, String campo) {
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.campo = campo == null ? "" : campo;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getCampo() {
        return campo;
    }

    public void setCampo(String campo) {
        this.campo = campo == null ? "" : campo;
    }
}
