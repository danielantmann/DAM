package org.example.practicaexamen.ui.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        String name,

        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {
}