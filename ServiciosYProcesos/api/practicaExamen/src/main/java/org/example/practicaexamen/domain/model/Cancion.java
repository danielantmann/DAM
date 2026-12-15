package org.example.practicaexamen.domain.model;

import lombok.With;

@With
public record Cancion(
        Long id,
        String titulo,
        String banda,
        Integer anio,
        Genero genero,
        Long propietarioId,
        String propietarioNombre
) {}