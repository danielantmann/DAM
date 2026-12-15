package org.example.practicaexamen.ui.controllers;

import jakarta.servlet.http.HttpSession;
import org.example.practicaexamen.domain.model.Cancion;
import org.example.practicaexamen.domain.model.Genero;
import org.example.practicaexamen.domain.model.Usuario;
import org.example.practicaexamen.domain.useCases.*;
import org.example.practicaexamen.ui.dto.*;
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
@RequestMapping("/rest/usuarios")
@RequiresAuth
public class UsuarioController {

    private final GetUsuariosUseCase getUsuariosUseCase;
    private final GetUsuarioPorIdUseCase getUsuarioPorIdUseCase;
    private final UpdateUsuarioUseCase updateUsuarioUseCase;
    private final DeleteUsuarioUseCase deleteUsuarioUseCase;
    private final GetMisCancionesUseCase getMisCancionesUseCase;
    private final GetGenerosUseCase getGenerosUseCase;
    private final AuthService authService;

    public UsuarioController(
            GetUsuariosUseCase getUsuariosUseCase,
            GetUsuarioPorIdUseCase getUsuarioPorIdUseCase,
            UpdateUsuarioUseCase updateUsuarioUseCase,
            DeleteUsuarioUseCase deleteUsuarioUseCase,
            GetMisCancionesUseCase getMisCancionesUseCase,
            GetGenerosUseCase getGenerosUseCase,
            AuthService authService
    ) {
        this.getUsuariosUseCase = getUsuariosUseCase;
        this.getUsuarioPorIdUseCase = getUsuarioPorIdUseCase;
        this.updateUsuarioUseCase = updateUsuarioUseCase;
        this.deleteUsuarioUseCase = deleteUsuarioUseCase;
        this.getMisCancionesUseCase = getMisCancionesUseCase;
        this.getGenerosUseCase = getGenerosUseCase;
        this.authService = authService;
    }

    @GetMapping
    public List<UserResponse> listarTodos(HttpSession session) {
        exigirAutenticado(session);
        return getUsuariosUseCase.execute().stream()
                .map(this::mapearUsuario)
                .toList();

        /* Equivalente con for de toda la vida:
        List<Usuario> usuarios = getUsuariosUseCase.execute();
        List<UserResponse> respuesta = new ArrayList<>();
        for (Usuario u : usuarios) {
            respuesta.add(mapearUsuario(u));
        }
        return respuesta;
        */
    }

    @GetMapping("/{id}")
    public UserResponse obtenerPorId(@PathVariable Long id, HttpSession session) {
        exigirAutenticado(session);
        return mapearUsuario(getUsuarioPorIdUseCase.execute(id));
    }

    @GetMapping("/{id}/canciones")
    public UserConCancionesResponse obtenerConCanciones(@PathVariable Long id, HttpSession session) {
        exigirAutenticado(session);
        Usuario usuario = getUsuarioPorIdUseCase.execute(id);
        List<Cancion> canciones = getMisCancionesUseCase.execute(id);
        return UserConCancionesResponse.fromDomain(usuario, rolesSet(usuario), canciones);
    }

    @GetMapping("/{id}/generos-canciones")
    public UserConGenerosYCancionesResponse obtenerConGenerosYCanciones(
            @PathVariable Long id,
            HttpSession session
    ) {
        exigirAutenticado(session);
        Usuario usuario = getUsuarioPorIdUseCase.execute(id);
        List<Cancion> cancionesUsuario = getMisCancionesUseCase.execute(id);

        List<GeneroConCancionesResponse> grupos = getGenerosUseCase.execute().stream()
                .map((Genero g) -> {
                    List<CancionResponseDTO> delGeneroYUsuario = cancionesUsuario.stream()
                            .filter(c -> c.genero() != null && g.id() != null && g.id().equals(c.genero().id()))
                            .map(CancionResponseDTO::fromDomain)
                            .toList();
                    return new GeneroConCancionesResponse(g.id(), g.nombre(), delGeneroYUsuario);
                })
                .filter(grupo -> !grupo.canciones().isEmpty())
                .toList();

        /* Equivalente con for de toda la vida:
        List<Genero> generos = getGenerosUseCase.execute();
        List<GeneroConCancionesResponse> grupos = new ArrayList<>();

        for (Genero g : generos) {
            List<CancionResponseDTO> delGeneroYUsuario = new ArrayList<>();
            for (Cancion c : cancionesUsuario) {
                if (c.genero() != null && g.id() != null && g.id().equals(c.genero().id())) {
                    delGeneroYUsuario.add(CancionResponseDTO::fromDomain(c));
                }
            }
            if (!delGeneroYUsuario.isEmpty()) {
                grupos.add(new GeneroConCancionesResponse(g.id(), g.nombre(), delGeneroYUsuario));
            }
        }
        */

        return UserConGenerosYCancionesResponse.fromDomain(usuario, grupos);
    }

    @PutMapping("/{id}")
    public UserResponse modificar(
            @PathVariable Long id,
            @RequestBody Usuario actualizacion,
            HttpSession session
    ) {
        exigirAutenticado(session);
        Usuario actualizado = updateUsuarioUseCase.execute(
                id,
                actualizacion.username(),
                actualizacion.email(),
                actualizacion.nombre(),
                actualizacion.password(),
                actualizacion.activado()
        );
        return mapearUsuario(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        exigirAutenticado(session);
        deleteUsuarioUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    private UserResponse mapearUsuario(Usuario usuario) {
        return new UserResponse(
                usuario.id(),
                usuario.username(),
                usuario.email(),
                usuario.nombre(),
                rolesSet(usuario)
        );
    }

    private Set<String> rolesSet(Usuario usuario) {
        return usuario.rol() == null || usuario.rol().isBlank()
                ? Set.of()
                : Set.of(usuario.rol());
    }

    private void exigirAutenticado(HttpSession session) {
        if (!authService.isAuthenticated(session)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión");
        }
    }
}