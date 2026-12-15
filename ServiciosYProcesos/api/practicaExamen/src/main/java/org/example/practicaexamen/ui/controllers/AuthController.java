package org.example.practicaexamen.ui.controllers;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.practicaexamen.data.model.RolesEntity;
import org.example.practicaexamen.data.model.UserEntity;
import org.example.practicaexamen.ui.dto.AuthResponse;
import org.example.practicaexamen.ui.dto.LoginRequest;
import org.example.practicaexamen.ui.dto.RegisterRequest;
import org.example.practicaexamen.ui.dto.UserResponse;
import org.example.practicaexamen.ui.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserEntity creado = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AuthResponse.ok(
                        "Usuario registrado. Revisa tu correo para activar la cuenta.",
                        toUserResponse(creado)
                ));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpSession session
    ) {
        Optional<UserEntity> optUser = authService.login(request.name(), request.password(), session);
        if (optUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(AuthResponse.messageOnly(false, "Credenciales inválidas."));
        }

        return ResponseEntity.ok(
                AuthResponse.ok("Login exitoso", toUserResponse(optUser.get()))
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<AuthResponse> logout(HttpSession session) {
        authService.logout(session);
        return ResponseEntity.ok(
                AuthResponse.messageOnly(true, "Logout exitoso")
        );
    }

    @GetMapping("/session")
    public ResponseEntity<AuthResponse> checkSession(HttpSession session) {
        if (!authService.isAuthenticated(session)) {
            return ResponseEntity.ok(
                    AuthResponse.messageOnly(false, "No autenticado")
            );
        }

        Long usuarioId = authService.getUsuarioIdFromSession(session);
        String username = authService.getUsernameFromSession(session);
        Set<String> roles = authService.getRolesFromSession(session);

        UserResponse activeUser = new UserResponse(usuarioId, username, null, null, roles);
        return ResponseEntity.ok(
                AuthResponse.ok("Sesión activa", activeUser)
        );
    }

    private UserResponse toUserResponse(UserEntity user) {
        Set<String> roles = user.getRoles() == null
                ? Set.of()
                : user.getRoles().stream()
                .map(RolesEntity::getRol)
                .collect(Collectors.toSet());

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getNombre(),
                roles
        );
    }
}