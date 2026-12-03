package com.borja.reservas.disciplina;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;

@Entity
@Table(name = "disciplina", schema = "reservas")
public class Disciplina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    protected Disciplina(){}

    public Disciplina(long id, String nombre){
        this.id = id;
        this.nombre = nombre;
    }

    public long getId() {
        return this.id;
    }

    public String getNombre(){
        return this.nombre;
    }
}
