package org.example.practicaexamen.ui.dto;

import org.example.practicaexamen.domain.model.Cancion;
import org.example.practicaexamen.domain.model.Genero;

import java.util.List;

public record GeneroConCancionesResponse(
        Long id,
        String nombre,
        List<CancionResponseDTO> canciones
) {
    public static GeneroConCancionesResponse fromDomain(Genero genero, List<Cancion> cancionesDelGenero) {
        List<CancionResponseDTO> cancionesDto = cancionesDelGenero == null
                ? List.of()
                : cancionesDelGenero.stream()
                .map(CancionResponseDTO::fromDomain)
                .toList();

        return new GeneroConCancionesResponse(
                genero.id(),
                genero.nombre(),
                cancionesDto
        );
    }
}