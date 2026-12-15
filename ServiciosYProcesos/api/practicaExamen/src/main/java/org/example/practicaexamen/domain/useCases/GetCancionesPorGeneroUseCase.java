package org.example.practicaexamen.domain.useCases;

import org.example.practicaexamen.data.CancionRepository;
import org.example.practicaexamen.data.GeneroRepository;
import org.example.practicaexamen.data.mappers.CancionMapper;
import org.example.practicaexamen.domain.model.Cancion;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class GetCancionesPorGeneroUseCase {

    private final GeneroRepository generoRepository;
    private final CancionRepository cancionRepository;
    private final CancionMapper cancionMapper;

    public GetCancionesPorGeneroUseCase(
            GeneroRepository generoRepository,
            CancionRepository cancionRepository,
            CancionMapper cancionMapper
    ) {
        this.generoRepository = generoRepository;
        this.cancionRepository = cancionRepository;
        this.cancionMapper = cancionMapper;
    }

    public List<List<Cancion>> execute() {
        return generoRepository.findAll().stream()
                .map(genero -> cancionMapper.toModelList(cancionRepository.findByGenero_Id(genero.getId())))
                .toList();
    }
}