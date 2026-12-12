package com.borja.reservas.usuario;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UsuarioAutenticacionService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioAutenticacionService(
            UsuarioRepository usuarioRepository
    ) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public UserDetails cargarPorEmail(String email) {
        String emailNormalizado = email.strip().toLowerCase(Locale.ROOT);

        Usuario usuario = usuarioRepository.findByEmail(emailNormalizado)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Usuario no encontrado")
                );
        return User.withUsername(usuario.getEmail())
                .password(usuario.getPasswordHash())
                .roles("USER")
                .disabled(!usuario.isActivo())
                .build();
    }
}
