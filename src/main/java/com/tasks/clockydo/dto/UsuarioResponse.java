package com.tasks.clockydo.dto;

import com.tasks.clockydo.model.RolUsuario;
import com.tasks.clockydo.model.Usuario;

import java.time.OffsetDateTime;

public record UsuarioResponse(
        Long id,
        String nombreCompleto,
        String correo,
        RolUsuario rol,
        OffsetDateTime fechaCreacion) {

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombreCompleto(),
                usuario.getCorreo(),
                usuario.getRol(),
                usuario.getFechaCreacion());
    }
}
