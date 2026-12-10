package com.borja.reservas.usuario;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;

import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder){
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario crearUsuario(String nombre, String email, String password){

        if(nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if(email == null || email.isBlank()){
            throw new IllegalArgumentException("El email es obligatorio");
        }

        if(password == null || password.isBlank()){
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }

        if(password.length() < 8){
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }

        if(password.getBytes(StandardCharsets.UTF_8).length > 72){
            throw new IllegalArgumentException("La contraseña no puede superar los 72 bytes en UTF-8");
        }

        String nombreNormalizado = nombre.strip();
        String emailNormalizado = email.strip().toLowerCase(Locale.ROOT);

        if(nombreNormalizado.length() > 100){
            throw new IllegalArgumentException("El nombre no puede superar los 100 caracteres");
        }

        if(emailNormalizado.length() > 254){
            throw new IllegalArgumentException("El correo no puede superar los 254 caracteres");
        }

        if(usuarioRepository.existsByEmail(emailNormalizado)){
            throw new UsuarioYaExisteException();
        }

        String passwordHash = passwordEncoder.encode(password);

        Usuario usuario = new Usuario(nombreNormalizado, emailNormalizado, passwordHash);

        return usuarioRepository.save(usuario);
    }

}
