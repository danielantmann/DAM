package org.example.practicaexamen.ui.dto;

import org.example.practicaexamen.domain.model.Cancion;

public record CancionResponseDTO(
        Long id,
        String titulo,
        String banda,
        Integer anio,
        String genero,
        Long propietarioId,
        String propietarioNombre
) {
    public static CancionResponseDTO fromDomain(Cancion cancion) {
        return new CancionResponseDTO(
                cancion.id(),
                cancion.titulo(),
                cancion.banda(),
                cancion.anio(),
                cancion.genero() != null ? cancion.genero().nombre() : null,
                cancion.propietarioId(),
                cancion.propietarioNombre()
        );
    }
}