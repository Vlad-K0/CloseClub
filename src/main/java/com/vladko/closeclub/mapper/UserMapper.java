package com.vladko.closeclub.mapper;

import com.vladko.closeclub.dto.CreateUserDTO;
import com.vladko.closeclub.dto.UpdateUserDTO;
import com.vladko.closeclub.dto.UserResponseDTO;
import com.vladko.closeclub.entity.User;
import java.util.List;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = UserAccessKeyMapper.class, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface UserMapper {

    UserResponseDTO toDto(User user);

    List<UserResponseDTO> toDtoList(List<User> users);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "keys", ignore = true)
    User toEntity(CreateUserDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "keys", ignore = true)
    void update(@MappingTarget User user, UpdateUserDTO dto);
}