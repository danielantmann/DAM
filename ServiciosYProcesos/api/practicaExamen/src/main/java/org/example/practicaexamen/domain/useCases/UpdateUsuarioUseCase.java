package org.example.practicaexamen.domain.useCases;

import org.example.practicaexamen.data.UserRepository;
import org.example.practicaexamen.data.model.UserEntity;
import org.example.practicaexamen.domain.model.Usuario;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UpdateUsuarioUseCase {

    private final UserRepository userRepository;

    public UpdateUsuarioUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public Usuario execute(Long id, String username, String email, String nombre, String password, Boolean activado) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        if (username != null && !username.isBlank()) {
            user.setName(username.trim());
        }
        if (email != null && !email.isBlank()) {
            user.setEmail(email.trim());
        }
        if (nombre != null && !nombre.isBlank()) {
            user.setNombre(nombre.trim());
        }
        if (password != null && !password.isBlank()) {
            user.setPassword(password);
        }
        if (activado != null) {
            user.setActivado(activado);
        }

        UserEntity guardada = userRepository.save(user);

        String rolPrincipal = (guardada.getRoles() == null || guardada.getRoles().isEmpty())
                ? "USER"
                : guardada.getRoles().iterator().next().toString();

        return new Usuario(
                guardada.getId(),
                guardada.getName(),
                guardada.getPassword(),
                guardada.getEmail(),
                guardada.getNombre(),
                rolPrincipal,
                guardada.getCodigoActivacion(),
                guardada.getActivado()
        );
    }
}