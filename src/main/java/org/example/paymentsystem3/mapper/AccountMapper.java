package org.example.paymentsystem3.mapper;

import org.example.paymentsystem3.model.dto.request.AccountRequestDto;
import org.example.paymentsystem3.model.dto.response.AccountResponseDto;
import org.example.paymentsystem3.model.dto.update.AccountUpdateDto;
import org.example.paymentsystem3.model.entity.AccountEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    AccountEntity toEntity(AccountRequestDto dto);

    @Mapping(source = "customer.id", target = "customerId")
    AccountResponseDto toResponseDTO(AccountEntity entity);

    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "accountNumber", ignore = true)
    void updateEntityFromDTO(AccountUpdateDto dto, @MappingTarget AccountEntity entity);
}