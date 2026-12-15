package ec.edu.ups.ingsoftware.consultorio.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "cita")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cita")
    private Long idCita;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_paciente", nullable = false)
    private Paciente paciente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_medico", nullable = false)
    private Medico medico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario_registro", nullable = false)
    private Usuario usuarioRegistro;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoCita estado;

    @Column(name = "motivo_consulta", length = 250)
    private String motivoConsulta;

    @Column(name = "motivo_ultimo_cambio", length = 250)
    private String motivoUltimoCambio;

    @Column(name = "observacion_atencion", length = 400)
    private String observacionAtencion;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    public Cita() {
    }

    public Cita(
            Paciente paciente,
            Medico medico,
            Usuario usuarioRegistro,
            LocalDate fecha,
            LocalTime horaInicio,
            LocalTime horaFin,
            String motivoConsulta,
            LocalDateTime ahora
    ) {
        this.paciente = paciente;
        this.medico = medico;
        this.usuarioRegistro = usuarioRegistro;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estado = EstadoCita.PENDIENTE;
        this.motivoConsulta = motivoConsulta;
        LocalDateTime marca = ahora == null ? LocalDateTime.now() : ahora;
        this.fechaCreacion = marca;
        this.fechaActualizacion = marca;
    }

    public void confirmar(String motivo, LocalDateTime ahora) {
        this.estado = EstadoCita.CONFIRMADA;
        this.motivoUltimoCambio = motivo;
        this.fechaActualizacion = ahora;
    }

    public void reprogramar(
            LocalDate nuevaFecha,
            LocalTime nuevaHoraInicio,
            LocalTime nuevaHoraFin,
            String motivo,
            LocalDateTime ahora
    ) {
        this.fecha = nuevaFecha;
        this.horaInicio = nuevaHoraInicio;
        this.horaFin = nuevaHoraFin;
        this.motivoUltimoCambio = motivo;
        this.fechaActualizacion = ahora;
    }

    public void cancelar(String motivo, LocalDateTime ahora) {
        this.estado = EstadoCita.CANCELADA;
        this.motivoUltimoCambio = motivo;
        this.fechaActualizacion = ahora;
    }

    public void marcarAtendida(String observacion, LocalDateTime ahora) {
        this.estado = EstadoCita.ATENDIDA;
        this.observacionAtencion = observacion;
        this.fechaActualizacion = ahora;
    }

    public void marcarNoAsistio(String observacion, LocalDateTime ahora) {
        this.estado = EstadoCita.NO_ASISTIO;
        this.observacionAtencion = observacion;
        this.fechaActualizacion = ahora;
    }

    public Long getIdCita() {
        return idCita;
    }

    public void setIdCita(Long idCita) {
        this.idCita = idCita;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    public Usuario getUsuarioRegistro() {
        return usuarioRegistro;
    }

    public void setUsuarioRegistro(Usuario usuarioRegistro) {
        this.usuarioRegistro = usuarioRegistro;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public void setEstado(EstadoCita estado) {
        this.estado = estado;
    }

    public String getMotivoConsulta() {
        return motivoConsulta;
    }

    public void setMotivoConsulta(String motivoConsulta) {
        this.motivoConsulta = motivoConsulta;
    }

    public String getMotivoUltimoCambio() {
        return motivoUltimoCambio;
    }

    public void setMotivoUltimoCambio(String motivoUltimoCambio) {
        this.motivoUltimoCambio = motivoUltimoCambio;
    }

    public String getObservacionAtencion() {
        return observacionAtencion;
    }

    public void setObservacionAtencion(String observacionAtencion) {
        this.observacionAtencion = observacionAtencion;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
