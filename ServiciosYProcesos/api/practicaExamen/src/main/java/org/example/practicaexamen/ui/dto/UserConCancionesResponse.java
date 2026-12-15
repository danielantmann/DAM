package org.example.practicaexamen.ui.dto;

import org.example.practicaexamen.domain.model.Cancion;
import org.example.practicaexamen.domain.model.Usuario;

import java.util.List;
import java.util.Set;

public record UserConCancionesResponse(
        Long id,
        String username,
        String email,
        String nombre,
        Set<String> roles,
        List<CancionResponseDTO> canciones
) {
    public static UserConCancionesResponse fromDomain(
            Usuario usuario,
            Set<String> roles,
            List<Cancion> cancionesUsuario
    ) {
        List<CancionResponseDTO> cancionesDto = cancionesUsuario == null
                ? List.of()
                : cancionesUsuario.stream()
                .map(CancionResponseDTO::fromDomain)
                .toList();

        return new UserConCancionesResponse(
                usuario.id(),
                usuario.username(),
                usuario.email(),
                usuario.nombre(),
                roles == null ? Set.of() : roles,
                cancionesDto
        );
    }
}