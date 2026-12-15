package ec.edu.ups.ingsoftware.consultorio.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "recordatorio_interno")
public class RecordatorioInterno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_recordatorio")
    private Long idRecordatorio;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cita", nullable = false, unique = true)
    private Cita cita;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_revisa")
    private Usuario usuarioRevisa;

    @Column(name = "fecha_cita_objetivo", nullable = false)
    private LocalDate fechaCitaObjetivo;

    @Column(name = "mensaje", nullable = false, length = 255)
    private String mensaje;

    @Column(name = "revisado", nullable = false)
    private boolean revisado = false;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Column(name = "fecha_revision")
    private LocalDateTime fechaRevision;

    public RecordatorioInterno() {
    }

    public RecordatorioInterno(Cita cita, LocalDate fechaCitaObjetivo, String mensaje) {
        this.cita = cita;
        this.fechaCitaObjetivo = fechaCitaObjetivo;
        this.mensaje = mensaje;
        this.revisado = false;
        this.activo = true;
    }

    public void marcarRevisado(Usuario usuario, LocalDateTime ahora) {
        this.revisado = true;
        this.usuarioRevisa = usuario;
        this.fechaRevision = ahora;
    }

    public void actualizarPorReprogramacion(LocalDate nuevaFechaObjetivo, String nuevoMensaje) {
        this.fechaCitaObjetivo = nuevaFechaObjetivo;
        this.mensaje = nuevoMensaje;
        this.revisado = false;
        this.usuarioRevisa = null;
        this.fechaRevision = null;
        this.activo = true;
    }

    public void desactivarAviso() {
        this.activo = false;
    }

    public Long getIdRecordatorio() {
        return idRecordatorio;
    }

    public void setIdRecordatorio(Long idRecordatorio) {
        this.idRecordatorio = idRecordatorio;
    }

    public Cita getCita() {
        return cita;
    }

    public void setCita(Cita cita) {
        this.cita = cita;
    }

    public Usuario getUsuarioRevisa() {
        return usuarioRevisa;
    }

    public void setUsuarioRevisa(Usuario usuarioRevisa) {
        this.usuarioRevisa = usuarioRevisa;
    }

    public LocalDate getFechaCitaObjetivo() {
        return fechaCitaObjetivo;
    }

    public void setFechaCitaObjetivo(LocalDate fechaCitaObjetivo) {
        this.fechaCitaObjetivo = fechaCitaObjetivo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public boolean isRevisado() {
        return revisado;
    }

    public void setRevisado(boolean revisado) {
        this.revisado = revisado;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(LocalDateTime fechaRevision) {
        this.fechaRevision = fechaRevision;
    }
}
