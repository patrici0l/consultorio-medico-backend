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
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "horario_medico")
public class HorarioMedico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_horario")
    private Long idHorario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_medico", nullable = false)
    private Medico medico;

    @Enumerated(EnumType.STRING)
    @Column(name = "dia_semana", nullable = false, length = 15)
    private DayOfWeek diaSemana;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(name = "duracion_bloque_min", nullable = false)
    private Integer duracionBloqueMin;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    public HorarioMedico() {
    }

    public HorarioMedico(
            Medico medico,
            DayOfWeek diaSemana,
            LocalTime horaInicio,
            LocalTime horaFin,
            Integer duracionBloqueMin
    ) {
        this.medico = medico;
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.duracionBloqueMin = duracionBloqueMin;
        this.activo = true;
    }

    public List<LocalTime> calcularBloques() {
        if (!activo || horaInicio == null || horaFin == null || duracionBloqueMin == null || duracionBloqueMin <= 0) {
            return List.of();
        }
        List<LocalTime> bloques = new ArrayList<>();
        LocalTime cursor = horaInicio;
        while (!cursor.plusMinutes(duracionBloqueMin).isAfter(horaFin)) {
            bloques.add(cursor);
            cursor = cursor.plusMinutes(duracionBloqueMin);
        }
        return List.copyOf(bloques);
    }

    public boolean seSolapaCon(DayOfWeek otroDia, LocalTime otroInicio, LocalTime otroFin) {
        if (!activo || diaSemana == null || otroDia == null || !diaSemana.equals(otroDia)) {
            return false;
        }
        if (horaInicio == null || horaFin == null || otroInicio == null || otroFin == null) {
            return false;
        }
        return horaInicio.isBefore(otroFin) && otroInicio.isBefore(horaFin);
    }

    public Long getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(Long idHorario) {
        this.idHorario = idHorario;
    }

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    public DayOfWeek getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(DayOfWeek diaSemana) {
        this.diaSemana = diaSemana;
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

    public Integer getDuracionBloqueMin() {
        return duracionBloqueMin;
    }

    public void setDuracionBloqueMin(Integer duracionBloqueMin) {
        this.duracionBloqueMin = duracionBloqueMin;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
