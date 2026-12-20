package org.example.practicaexamen.ui.service;

import jakarta.servlet.http.HttpSession;
import org.example.practicaexamen.data.RolesRepository;
import org.example.practicaexamen.data.UserRepository;
import org.example.practicaexamen.data.model.RolesEntity;
import org.example.practicaexamen.data.model.UserEntity;
import org.example.practicaexamen.ui.dto.RegisterRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {

    public static final String SESSION_USER_ID = "usuarioId";
    public static final String SESSION_USERNAME = "username";
    public static final String SESSION_ROLES = "roles";

    // Alternativa sin @Value (si la usas, quita activacionMinutos del campo, constructor y this.activacionMinutos):
    // private static final long ACTIVACION_MINUTOS = 15;

    private final UserRepository userRepository;
    private final RolesRepository rolesRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;
    private final long activacionMinutos;

    public AuthService(
            UserRepository userRepository,
            RolesRepository rolesRepository,
            PasswordEncoder passwordEncoder,
            MailService mailService,
            @Value("${app.auth.activacion-minutos:15}") long activacionMinutos
    ) {
        this.userRepository = userRepository;
        this.rolesRepository = rolesRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
        this.activacionMinutos = activacionMinutos;
    }

    // Constructor alternativo con static:
    // public AuthService(
    //         UserRepository userRepository,
    //         RolesRepository rolesRepository,
    //         PasswordEncoder passwordEncoder,
    //         MailService mailService
    // ) {
    //     this.userRepository = userRepository;
    //     this.rolesRepository = rolesRepository;
    //     this.passwordEncoder = passwordEncoder;
    //     this.mailService = mailService;
    // }

    @Transactional
    public UserEntity register(RegisterRequest req) {
        if (userRepository.existsByName(req.name())) {
            throw new IllegalArgumentException("El nombre de usuario ya existe");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        RolesEntity rolUser = rolesRepository.findByRol("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("No existe ROLE_USER en la tabla roles"));

        String codigo = UUID.randomUUID().toString();
        LocalDateTime expiraEn = LocalDateTime.now().plusMinutes(activacionMinutos);
        // Alternativa con static:
        // LocalDateTime expiraEn = LocalDateTime.now().plusMinutes(ACTIVACION_MINUTOS);

        UserEntity user = new UserEntity();
        user.setName(req.name());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setEmail(req.email());
        user.setNombre(req.nombre());
        user.setActivado(false);
        user.setCodigoActivacion(codigo);
        user.setCodigoActivacionExpiraEn(expiraEn);
        user.setRoles(Set.of(rolUser));

        UserEntity guardado = userRepository.save(user);
        mailService.enviarActivacion(guardado.getEmail(), guardado.getNombre(), codigo);
        return guardado;
    }

    @Transactional
    public boolean activar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return false;
        }

        return userRepository.findByCodigoActivacion(codigo)
                .map(user -> {
                    LocalDateTime expiraEn = user.getCodigoActivacionExpiraEn();
                    if (expiraEn == null || LocalDateTime.now().isAfter(expiraEn)) {
                        return false;
                    }

                    user.setActivado(true);
                    user.setCodigoActivacion(null);
                    user.setCodigoActivacionExpiraEn(null);
                    userRepository.save(user);
                    return true;
                })
                .orElse(false);
    }

    public Optional<UserEntity> login(String username, String password, HttpSession session) {
        Optional<UserEntity> optUser = userRepository.findByName(username);
        if (optUser.isEmpty()) {
            return Optional.empty();
        }

        UserEntity user = optUser.get();

        if (!passwordEncoder.matches(password, user.getPassword())) {
            return Optional.empty();
        }

        if (!Boolean.TRUE.equals(user.getActivado())) {
            throw new IllegalStateException("La cuenta no está activada. Revisa tu correo para activarla.");
        }

        Set<String> roles = Optional.ofNullable(user.getRoles())
                .orElse(Set.of())
                .stream()
                .map(RolesEntity::getRol)
                .collect(Collectors.toSet());

        if (session != null) {
            session.setAttribute(SESSION_USER_ID, user.getId());
            session.setAttribute(SESSION_USERNAME, user.getName());
            session.setAttribute(SESSION_ROLES, roles);
        }

        return Optional.of(user);
    }

    public void logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
    }

    public boolean isAuthenticated(HttpSession session) {
        return session != null && session.getAttribute(SESSION_USER_ID) != null;
    }

    public Long getUsuarioIdFromSession(HttpSession session) {
        if (!isAuthenticated(session)) {
            return null;
        }
        Object id = session.getAttribute(SESSION_USER_ID);
        return (id instanceof Long l) ? l : null;
    }

    public String getUsernameFromSession(HttpSession session) {
        if (!isAuthenticated(session)) {
            return null;
        }
        Object username = session.getAttribute(SESSION_USERNAME);
        return (username instanceof String s) ? s : null;
    }

    @SuppressWarnings("unchecked")
    public Set<String> getRolesFromSession(HttpSession session) {
        if (!isAuthenticated(session)) {
            return Set.of();
        }
        Object roles = session.getAttribute(SESSION_ROLES);
        if (roles instanceof Set<?> set) {
            return (Set<String>) set;
        }
        return Set.of();
    }

    public boolean hasRole(HttpSession session, String role) {
        return getRolesFromSession(session).contains(role);
    }

    public boolean isAdmin(HttpSession session) {
        return hasRole(session, "ROLE_ADMIN");
    }
}