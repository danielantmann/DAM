package org.example.practicaexamen.domain.useCases;

import org.example.practicaexamen.data.UserRepository;
import org.example.practicaexamen.data.model.UserEntity;
import org.example.practicaexamen.domain.model.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetUsuariosUseCase {

    private final UserRepository userRepository;

    public GetUsuariosUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Usuario> execute() {
        return userRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    private Usuario toDomain(UserEntity user) {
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