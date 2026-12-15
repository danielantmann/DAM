package org.example.practicaexamen.ui.controllers;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.practicaexamen.domain.model.Cancion;
import org.example.practicaexamen.domain.useCases.*;
import org.example.practicaexamen.ui.dto.CancionPostDTO;
import org.example.practicaexamen.ui.dto.CancionResponseDTO;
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
@RequestMapping("/rest/musica")
public class MusicaController {

    private final GetCancionesUseCase getCancionesUseCase;
    private final GetCancionesPorGeneroUseCase getCancionesPorGeneroUseCase;
    private final GetMisCancionesUseCase getMisCancionesUseCase;
    private final AddCancionUseCase addCancionUseCase;
    private final UpdateCancionUseCase updateCancionUseCase;
    private final DeleteCancionUseCase deleteCancionUseCase;
    private final AuthService authService;

    public MusicaController(
            GetCancionesUseCase getCancionesUseCase,
            GetCancionesPorGeneroUseCase getCancionesPorGeneroUseCase,
            GetMisCancionesUseCase getMisCancionesUseCase,
            AddCancionUseCase addCancionUseCase,
            UpdateCancionUseCase updateCancionUseCase,
            DeleteCancionUseCase deleteCancionUseCase,
            AuthService authService
    ) {
        this.getCancionesUseCase = getCancionesUseCase;
        this.getCancionesPorGeneroUseCase = getCancionesPorGeneroUseCase;
        this.getMisCancionesUseCase = getMisCancionesUseCase;
        this.addCancionUseCase = addCancionUseCase;
        this.updateCancionUseCase = updateCancionUseCase;
        this.deleteCancionUseCase = deleteCancionUseCase;
        this.authService = authService;
    }

    // Público: lista plana de canciones
    @GetMapping
    public List<CancionResponseDTO> listarTodas() {
        return getCancionesUseCase.execute().stream()
                .map(CancionResponseDTO::fromDomain)
                .toList();

        /* Equivalente con for de toda la vida:
        List<Cancion> canciones = getCancionesUseCase.execute();
        List<CancionResponseDTO> resultado = new ArrayList<>();
        for (Cancion c : canciones) {
            resultado.add(CancionResponseDTO::fromDomain(c));
        }
        return resultado;
        */
    }

    // Público: lista dentro de una lista (agrupadas por género)
    @GetMapping("/por-genero")
    public List<List<CancionResponseDTO>> listarPorGenero() {
        return getCancionesPorGeneroUseCase.execute().stream()
                .map(listaGenero -> listaGenero.stream()
                        .map(CancionResponseDTO::fromDomain)
                        .toList())
                .toList();

        /* Equivalente con for de toda la vida:
        List<List<Cancion>> agrupadas = getCancionesPorGeneroUseCase.execute();
        List<List<CancionResponseDTO>> resultado = new ArrayList<>();
        for (List<Cancion> listaGenero : agrupadas) {
            List<CancionResponseDTO> dtosGenero = new ArrayList<>();
            for (Cancion c : listaGenero) {
                dtosGenero.add(CancionResponseDTO::fromDomain(c));
            }
            resultado.add(dtosGenero);
        }
        return resultado;
        */
    }

    // Protegido: canciones del usuario en sesión
    @RequiresAuth
    @GetMapping("/mias")
    public List<CancionResponseDTO> misCanciones(HttpSession session) {
        Long usuarioId = exigirUsuarioId(session);
        return getMisCancionesUseCase.execute(usuarioId).stream()
                .map(CancionResponseDTO::fromDomain)
                .toList();

        /* Equivalente con for de toda la vida:
        List<Cancion> canciones = getMisCancionesUseCase.execute(usuarioId);
        List<CancionResponseDTO> resultado = new ArrayList<>();
        for (Cancion c : canciones) {
            resultado.add(CancionResponseDTO::fromDomain(c));
        }
        return resultado;
        */
    }

    // Protegido: crear canción ligada al usuario en sesión
    @RequiresAuth
    @PostMapping
    public ResponseEntity<CancionResponseDTO> crear(
            @Valid @RequestBody CancionPostDTO dto,
            HttpSession session
    ) {
        Long usuarioId = exigirUsuarioId(session);
        var creada = addCancionUseCase.execute(
                dto.titulo(),
                dto.banda(),
                dto.anio(),
                dto.generoId(),
                usuarioId
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(CancionResponseDTO.fromDomain(creada));
    }

    // Protegido: editar canción (propietario o admin)
    @RequiresAuth
    @PutMapping("/{id}")
    public CancionResponseDTO actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CancionPostDTO dto,
            HttpSession session
    ) {
        Long usuarioId = exigirUsuarioId(session);
        Set<String> roles = authService.getRolesFromSession(session);
        var actualizada = updateCancionUseCase.execute(
                id,
                dto.titulo(),
                dto.banda(),
                dto.anio(),
                dto.generoId(),
                usuarioId,
                roles
        );
        return CancionResponseDTO.fromDomain(actualizada);
    }

    // Protegido: borrar canción (propietario o admin)
    @RequiresAuth
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        Long usuarioId = exigirUsuarioId(session);
        Set<String> roles = authService.getRolesFromSession(session);
        deleteCancionUseCase.execute(id, usuarioId, roles);
        return ResponseEntity.noContent().build();
    }

    private Long exigirUsuarioId(HttpSession session) {
        if (!authService.isAuthenticated(session)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión");
        }
        return authService.getUsuarioIdFromSession(session);
    }
}