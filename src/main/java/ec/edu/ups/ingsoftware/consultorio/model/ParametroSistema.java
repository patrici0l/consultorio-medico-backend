package ec.edu.ups.ingsoftware.consultorio.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "parametro_sistema")
public class ParametroSistema {

    @Id
    @Column(name = "clave_parametro", nullable = false, length = 60)
    private String claveParametro;

    @Column(name = "valor_parametro", nullable = false, length = 150)
    private String valorParametro;

    @Column(name = "descripcion", nullable = false, length = 255)
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_actualiza")
    private Usuario usuarioActualiza;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion = LocalDateTime.now();

    public ParametroSistema() {
    }

    public ParametroSistema(String claveParametro, String valorParametro, String descripcion, Usuario usuarioActualiza) {
        this.claveParametro = claveParametro;
        this.valorParametro = valorParametro;
        this.descripcion = descripcion;
        this.usuarioActualiza = usuarioActualiza;
        this.fechaActualizacion = LocalDateTime.now();
    }

    public String getClaveParametro() {
        return claveParametro;
    }

    public void setClaveParametro(String claveParametro) {
        this.claveParametro = claveParametro;
    }

    public String getValorParametro() {
        return valorParametro;
    }

    public void setValorParametro(String valorParametro) {
        this.valorParametro = valorParametro;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Usuario getUsuarioActualiza() {
        return usuarioActualiza;
    }

    public void setUsuarioActualiza(Usuario usuarioActualiza) {
        this.usuarioActualiza = usuarioActualiza;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
