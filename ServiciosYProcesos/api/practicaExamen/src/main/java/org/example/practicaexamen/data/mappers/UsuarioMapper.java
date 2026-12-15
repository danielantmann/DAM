package org.example.practicaexamen.data.mappers;

import org.example.practicaexamen.data.model.UserEntity;
import org.example.practicaexamen.domain.model.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(source = "name", target = "username")
    @Mapping(target = "rol", ignore = true)
    Usuario toModel(UserEntity entity);

    @Mapping(source = "username", target = "name")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "roles", ignore = true)
    UserEntity toEntity(Usuario usuario);

    List<Usuario> toModelList(List<UserEntity> entities);
}