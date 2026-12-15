package org.example.practicaexamen.ui.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CancionPostDTO(
        @NotBlank String titulo,
        @NotBlank String banda,
        Integer anio,
        @NotNull Long generoId
) {}