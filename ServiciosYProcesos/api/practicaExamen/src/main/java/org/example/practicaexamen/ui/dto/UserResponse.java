package org.example.practicaexamen.ui.dto;

import java.util.Set;

public record UserResponse(
        Long id,
        String username,
        String email,
        String nombre,
        Set<String> roles
) {
}