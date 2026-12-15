package org.example.practicaexamen.domain.useCases;

import org.example.practicaexamen.data.GeneroRepository;
import org.example.practicaexamen.data.model.GeneroEntity;
import org.example.practicaexamen.domain.model.Genero;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AddGeneroUseCase {

    private final GeneroRepository generoRepository;

    public AddGeneroUseCase(GeneroRepository generoRepository) {
        this.generoRepository = generoRepository;
    }

    @Transactional
    public Genero execute(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre del género es obligatorio");
        }

        GeneroEntity entity = GeneroEntity.builder()
                .nombre(nombre.trim())
                .build();

        GeneroEntity guardada = generoRepository.save(entity);
        return new Genero(guardada.getId(), guardada.getNombre());
    }
}