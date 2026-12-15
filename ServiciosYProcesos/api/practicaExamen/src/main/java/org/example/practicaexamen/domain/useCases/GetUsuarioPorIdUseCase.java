package org.example.practicaexamen.domain.useCases;

import org.example.practicaexamen.data.UserRepository;
import org.example.practicaexamen.data.model.UserEntity;
import org.example.practicaexamen.domain.model.Usuario;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GetUsuarioPorIdUseCase {

    private final UserRepository userRepository;

    public GetUsuarioPorIdUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Usuario execute(Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        String rolPrincipal = (user.getRoles() == null || user.getRoles().isEmpty())
                ? "USER"
                : user.getRoles().iterator().next().toString();

        return new Usuario(
                user.getId(),
                user.getName(),
                user.getPassword(),
                user.getEmail(),
                user.getNombre(),
                rolPrincipal,
                user.getCodigoActivacion(),
                user.getActivado()
        );
    }
}