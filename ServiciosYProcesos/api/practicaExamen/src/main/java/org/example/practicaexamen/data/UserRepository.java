package org.example.practicaexamen.data;

import org.example.practicaexamen.data.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByName(String name);
    Optional<UserEntity> findByEmail(String email);
    Optional<UserEntity> findByCodigoActivacion(String codigoActivacion);
    boolean existsByName(String name);
    boolean existsByEmail(String email);
}