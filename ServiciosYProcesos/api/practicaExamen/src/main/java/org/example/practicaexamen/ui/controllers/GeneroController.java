package org.example.practicaexamen.ui.controllers;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.practicaexamen.domain.model.Genero;
import org.example.practicaexamen.domain.useCases.AddGeneroUseCase;
import org.example.practicaexamen.domain.useCases.GetGenerosUseCase;
import org.example.practicaexamen.ui.dto.GeneroPostDTO;
import org.example.practicaexamen.ui.dto.GeneroResponseDTO;
import org.example.practicaexamen.ui.interceptor.RequiresAuth;
import org.example.practicaexamen.ui.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/rest/generos")
public class GeneroController {

    private final GetGenerosUseCase getGenerosUseCase;
    private final AddGeneroUseCase addGeneroUseCase;
    private final AuthService authService;

    public GeneroController(
            GetGenerosUseCase getGenerosUseCase,
            AddGeneroUseCase addGeneroUseCase,
            AuthService authService
    ) {
        this.getGenerosUseCase = getGenerosUseCase;
        this.addGeneroUseCase = addGeneroUseCase;
        this.authService = authService;
    }

    @GetMapping
    public List<GeneroResponseDTO> listarTodos() {
        return getGenerosUseCase.execute().stream()
                .map(GeneroResponseDTO::fromDomain)
                .toList();

        /* Equivalente con for de toda la vida:
        List<Genero> generos = getGenerosUseCase.execute();
        List<GeneroResponseDTO> resultado = new ArrayList<>();
        for (Genero g : generos) {
            resultado.add(GeneroResponseDTO::fromDomain(g));
        }
        return resultado;
        */
    }

    @RequiresAuth(admin = true)
    @PostMapping
    public ResponseEntity<GeneroResponseDTO> crear(
            @Valid @RequestBody GeneroPostDTO dto,
            HttpSession session
    ) {
        if (!authService.isAuthenticated(session)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión");
        }
        Set<String> roles = authService.getRolesFromSession(session);
        if (roles == null || !roles.contains("ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo un ADMIN puede crear géneros");
        }

        var creado = addGeneroUseCase.execute(dto.nombre());
        return ResponseEntity.status(HttpStatus.CREATED).body(GeneroResponseDTO.fromDomain(creado));
    }
}