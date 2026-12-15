package org.example.practicaexamen.domain.useCases;

import org.example.practicaexamen.data.mappers.CancionMapper;
import org.example.practicaexamen.data.model.CancionEntity;
import org.example.practicaexamen.data.model.GeneroEntity;
import org.example.practicaexamen.data.model.UserEntity;
import org.example.practicaexamen.data.CancionRepository;
import org.example.practicaexamen.data.GeneroRepository;
import org.example.practicaexamen.data.UserRepository;
import org.example.practicaexamen.domain.model.Cancion;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AddCancionUseCase {

    private final CancionRepository cancionRepository;
    private final GeneroRepository generoRepository;
    private final UserRepository userRepository;
    private final CancionMapper cancionMapper;

    public AddCancionUseCase(
            CancionRepository cancionRepository,
            GeneroRepository generoRepository,
            UserRepository userRepository,
            CancionMapper cancionMapper
    ) {
        this.cancionRepository = cancionRepository;
        this.generoRepository = generoRepository;
        this.userRepository = userRepository;
        this.cancionMapper = cancionMapper;
    }

    @Transactional
    public Cancion execute(String titulo, String banda, Integer anio, Long generoId, Long usuarioId) {
        UserEntity propietario = userRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        GeneroEntity genero = generoRepository.findById(generoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Género no encontrado"));

        CancionEntity entity = CancionEntity.builder()
                .titulo(titulo)
                .banda(banda)
                .anio(anio)
                .genero(genero)
                .propietario(propietario)
                .build();

        return cancionMapper.toModel(cancionRepository.save(entity));
    }
}