package com.borja.reservas.claseprogramada;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity
@Table(name = "clase_programada", schema = "reservas")
public class ClaseProgramada {
    private static final int DURACION_MINUTOS = 90;
    private static final int CAPACIDAD = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "disciplina_id", nullable = false)
    private long disciplinaId;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;


    protected ClaseProgramada(){
    }

    public ClaseProgramada(long id, long disciplinaId, LocalDate fecha, LocalTime horaInicio){
        this.id = id;
        this.disciplinaId = disciplinaId;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
    }

    public long getId(){
        return this.id;
    }

    public long getDisciplinaId(){
        return this.disciplinaId;
    }

    public LocalDate getFecha(){
        return this.fecha;
    }

    public LocalTime getHoraInicio(){
        return this.horaInicio;
    }

    public int getCapacidad(){
        return CAPACIDAD;
    }

    //Devuelve una nueva hora con los minutos sumados
    public LocalTime getHoraFin(){
        return this.horaInicio.plusMinutes(DURACION_MINUTOS);
    }
}
