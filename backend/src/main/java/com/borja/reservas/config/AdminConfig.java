package com.borja.reservas.config;

import com.borja.reservas.usuario.UsuarioAutenticacionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class AdminConfig {

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder,
            UsuarioAutenticacionService usuarioAutenticacionService,
            @Value("${app.admin.username}") String username,
            @Value("${app.admin.password}") String password
    ) {
        var administrador = User.withUsername(username)
                .password(passwordEncoder.encode(password))
                .roles("ADMIN")
                .build();

        var administradores = new InMemoryUserDetailsManager(administrador);

        return identificador -> {
            if(administradores.userExists(identificador)) {
                return administradores.loadUserByUsername(identificador);
            }

            return usuarioAutenticacionService.cargarPorEmail(identificador);
        };
    }

}
