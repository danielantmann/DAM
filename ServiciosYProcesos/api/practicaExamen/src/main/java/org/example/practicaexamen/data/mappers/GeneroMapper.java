package org.example.practicaexamen.data.mappers;

import org.example.practicaexamen.data.model.GeneroEntity;
import org.example.practicaexamen.domain.model.Genero;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GeneroMapper {

    Genero toModel(GeneroEntity entity);

    GeneroEntity toEntity(Genero genero);

    List<Genero> toModelList(List<GeneroEntity> entities);
}