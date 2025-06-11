package org.example.paymentsystem3.mapper;

import org.example.paymentsystem3.model.dto.request.CustomerRequestDto;
import org.example.paymentsystem3.model.dto.response.CustomerResponseDto;
import org.example.paymentsystem3.model.dto.update.CustomerUpdateDto;
import org.example.paymentsystem3.model.entity.CustomerEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customerStatus", ignore = true)
    @Mapping(target = "monthlyTransactionAmount", ignore = true)
    @Mapping(target = "lastTransactionDate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "accounts", ignore = true)
    @Mapping(target = "cards", ignore = true)
    @Mapping(target = "transactions", ignore = true)
    CustomerEntity toEntity(CustomerRequestDto dto);

    CustomerResponseDto toResponseDTO(CustomerEntity entity);

    @Mapping(target = "customerStatus", ignore = true)
    @Mapping(target = "monthlyTransactionAmount", ignore = true)
    @Mapping(target = "lastTransactionDate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "accounts", ignore = true)
    @Mapping(target = "cards", ignore = true)
    @Mapping(target = "transactions", ignore = true)
    @Mapping(target = "finCode", ignore = true)
    void updateEntityFromDTO(CustomerUpdateDto dto, @MappingTarget CustomerEntity entity);
}
