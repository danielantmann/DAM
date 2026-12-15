package org.example.practicaexamen.domain.useCases;

import org.example.practicaexamen.data.mappers.CancionMapper;
import org.example.practicaexamen.data.model.CancionEntity;
import org.example.practicaexamen.data.model.GeneroEntity;
import org.example.practicaexamen.data.CancionRepository;
import org.example.practicaexamen.data.GeneroRepository;
import org.example.practicaexamen.domain.model.Cancion;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
public class UpdateCancionUseCase {

    private final CancionRepository cancionRepository;
    private final GeneroRepository generoRepository;
    private final CancionMapper cancionMapper;

    public UpdateCancionUseCase(
            CancionRepository cancionRepository,
            GeneroRepository generoRepository,
            CancionMapper cancionMapper
    ) {
        this.cancionRepository = cancionRepository;
        this.generoRepository = generoRepository;
        this.cancionMapper = cancionMapper;
    }

    @Transactional
    public Cancion execute(Long id, String titulo, String banda, Integer anio, Long generoId, Long usuarioId, Set<String> roles) {
        CancionEntity entity = cancionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Canción no encontrada"));

        verificarPermiso(entity, usuarioId, roles);

        GeneroEntity genero = generoRepository.findById(generoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Género no encontrado"));

        entity.setTitulo(titulo);
        entity.setBanda(banda);
        entity.setAnio(anio);
        entity.setGenero(genero);

        return cancionMapper.toModel(cancionRepository.save(entity));
    }

    private void verificarPermiso(CancionEntity entity, Long usuarioId, Set<String> roles) {
        boolean esAdmin = roles != null && (roles.contains("ROLE_ADMIN") || roles.contains("ADMIN"));
        boolean esPropietario = entity.getPropietario() != null && entity.getPropietario().getId().equals(usuarioId);

        if (!(esAdmin || esPropietario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso para editar esta canción");
        }
    }
}