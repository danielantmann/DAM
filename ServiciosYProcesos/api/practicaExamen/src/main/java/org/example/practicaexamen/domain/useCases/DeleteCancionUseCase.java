package org.example.practicaexamen.domain.useCases;

import org.example.practicaexamen.data.model.CancionEntity;
import org.example.practicaexamen.data.CancionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
public class DeleteCancionUseCase {

    private final CancionRepository cancionRepository;

    public DeleteCancionUseCase(CancionRepository cancionRepository) {
        this.cancionRepository = cancionRepository;
    }

    @Transactional
    public void execute(Long id, Long usuarioId, Set<String> roles) {
        CancionEntity entity = cancionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Canción no encontrada"));

        boolean esAdmin = roles != null && (roles.contains("ROLE_ADMIN") || roles.contains("ADMIN"));
        boolean esPropietario = entity.getPropietario() != null && entity.getPropietario().getId().equals(usuarioId);

        if (!(esAdmin || esPropietario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso para borrar esta canción");
        }

        cancionRepository.delete(entity);
    }
}