package org.example.practicaexamen.ui.dto;

import org.example.practicaexamen.domain.model.Usuario;

import java.util.List;

public record UserConGenerosYCancionesResponse(
        Long id,
        String username,
        String email,
        String nombre,
        String rol,
        Boolean activado,
        List<GeneroConCancionesResponse> generos
) {
    public static UserConGenerosYCancionesResponse fromDomain(
            Usuario usuario,
            List<GeneroConCancionesResponse> generosConCanciones
    ) {
        return new UserConGenerosYCancionesResponse(
                usuario.id(),
                usuario.username(),
                usuario.email(),
                usuario.nombre(),
                usuario.rol(),
                usuario.activado(),
                generosConCanciones == null ? List.of() : generosConCanciones
        );
    }
}