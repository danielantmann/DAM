package org.example.practicaexamen.ui.dto;

import org.example.practicaexamen.domain.model.Genero;

public record GeneroResponseDTO(
        Long id,
        String nombre
) {
    public static GeneroResponseDTO fromDomain(Genero genero) {
        return new GeneroResponseDTO(
                genero.id(),
                genero.nombre()
        );
    }
}