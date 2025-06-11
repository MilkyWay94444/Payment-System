package org.example.paymentsystem3.mapper;

import org.example.paymentsystem3.model.dto.response.LoginResponseDto;
import org.example.paymentsystem3.model.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuthMapper {

    @Mapping(source = "id", target = "userId")
    @Mapping(target = "token", ignore = true)
    @Mapping(target = "tokenType", constant = "Bearer")
    LoginResponseDto toLoginResponse(UserEntity user);
}
