package com.borja.reservas.reserva;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "reserva", schema = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private long usuarioId;

    @Column(name = "clase_programada_id", nullable = false)
    private long claseProgramadaId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 10)
    private EstadoReserva estado = EstadoReserva.ACTIVA;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private Instant creadaEn;

    protected Reserva(){

    }

    public Reserva(
            long usuarioId,
            long claseProgramadaId,
            Instant creadaEn
    ){
        this.usuarioId = usuarioId;
        this.claseProgramadaId = claseProgramadaId;
        this.creadaEn = creadaEn;
    }

    public Long getId(){
        return id;
    }

    public long getUsuarioId(){
        return usuarioId;
    }

    public long getClaseProgramadaId(){
        return claseProgramadaId;
    }

    public EstadoReserva getEstado(){
        return estado;
    }

    public Instant getCreadaEn(){
        return creadaEn;
    }
}
