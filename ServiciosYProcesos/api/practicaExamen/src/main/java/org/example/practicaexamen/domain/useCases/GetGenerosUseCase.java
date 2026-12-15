package org.example.practicaexamen.domain.useCases;

import org.example.practicaexamen.data.GeneroRepository;
import org.example.practicaexamen.domain.model.Genero;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetGenerosUseCase {

    private final GeneroRepository generoRepository;

    public GetGenerosUseCase(GeneroRepository generoRepository) {
        this.generoRepository = generoRepository;
    }

    @Transactional(readOnly = true)
    public List<Genero> execute() {
        return generoRepository.findAll().stream()
                .map(entity -> new Genero(entity.getId(), entity.getNombre()))
                .toList();
    }
}