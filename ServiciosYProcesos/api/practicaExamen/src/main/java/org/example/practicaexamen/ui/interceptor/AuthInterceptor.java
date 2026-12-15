package org.example.practicaexamen.ui.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.practicaexamen.ui.service.AuthService;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.Set;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final AuthService authService;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(AuthService authService, ObjectMapper objectMapper) {
        this.authService = authService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        String path = request.getRequestURI();

        // Rutas públicas: auth/activación, consola H2 y error
        if (path.startsWith("/auth/") || path.startsWith("/h2-console") || path.equals("/error")) {
            return true;
        }

        RequiresAuth requiresAuth = AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getMethod(), RequiresAuth.class);
        if (requiresAuth == null) {
            requiresAuth = AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getBeanType(), RequiresAuth.class);
        }

        // Si no tiene @RequiresAuth, pasa libre (útil para GET públicos)
        if (requiresAuth == null) {
            return true;
        }

        HttpSession session = request.getSession(false);
        if (!authService.isAuthenticated(session)) {
            sendJsonError(response, HttpStatus.UNAUTHORIZED, "Debe iniciar sesión");
            return false;
        }

        if (requiresAuth.admin()) {
            Set<String> roles = authService.getRolesFromSession(session);
            if (roles == null || !roles.contains("ADMIN")) {
                sendJsonError(response, HttpStatus.FORBIDDEN, "Se requieren permisos de administrador");
                return false;
            }
        }

        return true;
    }

    private void sendJsonError(HttpServletResponse response, HttpStatus status, String message) throws Exception {
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Map.of("success", false, "message", message)));
    }
}