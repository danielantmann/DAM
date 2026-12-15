package org.example.practicaexamen.domain.useCases;

import org.example.practicaexamen.data.mappers.CancionMapper;
import org.example.practicaexamen.data.CancionRepository;
import org.example.practicaexamen.domain.model.Cancion;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class GetMisCancionesUseCase {

    private final CancionRepository cancionRepository;
    private final CancionMapper cancionMapper;

    public GetMisCancionesUseCase(CancionRepository cancionRepository, CancionMapper cancionMapper) {
        this.cancionRepository = cancionRepository;
        this.cancionMapper = cancionMapper;
    }

    public List<Cancion> execute(Long usuarioId) {
        return cancionMapper.toModelList(cancionRepository.findByPropietario_Id(usuarioId));
    }
}