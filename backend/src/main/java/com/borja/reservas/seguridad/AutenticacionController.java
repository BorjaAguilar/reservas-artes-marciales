package com.borja.reservas.seguridad;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AutenticacionController {

    @GetMapping("/api/auth/me")
    public UsuarioAutenticadoResponse consultarUsuarioActual(
            Authentication authentication
    ) {
        return new UsuarioAutenticadoResponse(
                authentication.getName(),
                authentication.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
        );
    }
}
