package org.example.practicaexamen.ui.dto;

public record AuthResponse(
        boolean success,
        String message,
        UserResponse usuario
) {
    public static AuthResponse ok(String message, UserResponse usuario) {
        return new AuthResponse(true, message, usuario);
    }

    public static AuthResponse messageOnly(boolean success, String message) {
        return new AuthResponse(success, message, null);
    }
}