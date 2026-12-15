package org.example.practicaexamen.domain.model;

import lombok.With;

@With
public record Usuario(
        Long id,
        String username,
        String password,
        String email,
        String nombre,
        String rol,
        String codigoActivacion,
        Boolean activado
) {
    public Usuario(Long id, String username, String password, String email, String nombre, String rol, String codigoActivacion) {
        this(id, username, password, email, nombre, rol, codigoActivacion, false);
    }
}