package org.example.practicaexamen.domain.model;

import lombok.With;

@With
public record Genero(
        Long id,
        String nombre
) {}