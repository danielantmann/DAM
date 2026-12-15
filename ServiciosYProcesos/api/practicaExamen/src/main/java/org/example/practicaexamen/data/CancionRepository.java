package org.example.practicaexamen.data;

import org.example.practicaexamen.data.model.CancionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CancionRepository extends JpaRepository<CancionEntity, Long> {
    List<CancionEntity> findByPropietario_Id(Long usuarioId);
    List<CancionEntity> findByGenero_Id(Long generoId);
}