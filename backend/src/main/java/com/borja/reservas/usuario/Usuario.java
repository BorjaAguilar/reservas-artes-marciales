package com.borja.reservas.usuario;


import jakarta.persistence.*;

@Entity
@Table(name = "usuario", schema = "reservas")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false)
    private boolean activo = true;


    protected Usuario(){

    }

    public Usuario(String nombre, String email, String passwordHash){
        this.nombre = nombre;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public Long getId(){
        return id;
    }

    public String getNombre(){
        return nombre;
    }

    public String getEmail(){
        return email;
    }

    public boolean isActivo(){
        return activo;
    }

    String getPasswordHash(){
        return passwordHash;
    }

}
