package com.borja.reservas.usuario;

public record UsuarioResponse(

        Long id,
        String nombre,
        String email,
        boolean activo
) {
}
