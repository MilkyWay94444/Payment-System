package org.example.paymentsystem3.mapper;

import org.example.paymentsystem3.model.dto.request.UserRequestDto;
import org.example.paymentsystem3.model.dto.response.UserResponseDto;
import org.example.paymentsystem3.model.dto.update.UserUpdateDto;
import org.example.paymentsystem3.model.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {

    UserResponseDto toResponseDto(UserEntity user);

    List<UserResponseDto> toResponseDtoList(List<UserEntity> users);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lastLoginDate", ignore = true)
    @Mapping(target = "registrationDate", ignore = true)
    @Mapping(target = "status", constant = "ACTIVE")
    UserEntity toEntity(UserRequestDto requestDto);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lastLoginDate", ignore = true)
    @Mapping(target = "registrationDate", ignore = true)
    @Mapping(target = "userIdentifier", ignore = true)
    void updateEntityFromDto(UserUpdateDto updateDto, @MappingTarget UserEntity user);
}