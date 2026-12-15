package org.example.practicaexamen.data.mappers;

import org.example.practicaexamen.data.model.CancionEntity;
import org.example.practicaexamen.domain.model.Cancion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {GeneroMapper.class})
public interface CancionMapper {

    @Mapping(source = "propietario.id", target = "propietarioId")
    @Mapping(source = "propietario.name", target = "propietarioNombre")
    Cancion toModel(CancionEntity entity);

    @Mapping(target = "propietario", ignore = true)
    CancionEntity toEntity(Cancion cancion);

    List<Cancion> toModelList(List<CancionEntity> entities);
}