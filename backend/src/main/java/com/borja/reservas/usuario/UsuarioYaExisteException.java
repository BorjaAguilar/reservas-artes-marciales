package com.borja.reservas.usuario;

public class UsuarioYaExisteException extends RuntimeException{

    public UsuarioYaExisteException(){
        super("Ya existe un usuario con ese correo");
    }
}
