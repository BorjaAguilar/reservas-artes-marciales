package com.borja.reservas.seguridad;

import java.util.List;

public record UsuarioAutenticadoResponse(
        String identificador,
        List<String> permisos
) {
}
