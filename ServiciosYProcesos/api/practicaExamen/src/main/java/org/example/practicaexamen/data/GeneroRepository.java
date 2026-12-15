package org.example.practicaexamen.data;

import org.example.practicaexamen.data.model.GeneroEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GeneroRepository extends JpaRepository<GeneroEntity, Long> {
    Optional<GeneroEntity> findByNombreIgnoreCase(String nombre);
}