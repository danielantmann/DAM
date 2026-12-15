package org.example.practicaexamen.ui.dto;

import jakarta.validation.constraints.NotBlank;

public record GeneroPostDTO(
        @NotBlank(message = "El nombre del género es obligatorio")
        String nombre
) {}