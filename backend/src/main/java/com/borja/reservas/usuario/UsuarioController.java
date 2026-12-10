package com.borja.reservas.usuario;


import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService){
        this.usuarioService = usuarioService;
    }

    @PostMapping("/api/usuarios")
    public ResponseEntity<UsuarioResponse> crearUsuario(
            @Valid @RequestBody CrearUsuarioRequest solicitud
    ) {
        Usuario usuario = usuarioService.crearUsuario(
                solicitud.nombre(),
                solicitud.email(),
                solicitud.password()
        );

        UsuarioResponse respuesta = new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.isActivo()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }
}
