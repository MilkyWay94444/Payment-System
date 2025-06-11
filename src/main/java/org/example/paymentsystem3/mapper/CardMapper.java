package org.example.paymentsystem3.mapper;

import org.example.paymentsystem3.model.dto.request.CardRequestDto;
import org.example.paymentsystem3.model.dto.response.CardResponseDto;
import org.example.paymentsystem3.model.dto.update.CardUpdateDto;
import org.example.paymentsystem3.model.entity.CardEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CardMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(source = "status", target = "cardStatus")
    CardEntity toEntity(CardRequestDto dto);

    @Mapping(source = "customer.id", target = "customerId")
    @Mapping(source = "cardStatus", target = "status")
    CardResponseDto toResponseDTO(CardEntity entity);

    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "cardNumber", ignore = true)
    @Mapping(target = "cardStatus", ignore = true)
    void updateEntityFromDTO(CardUpdateDto dto, @MappingTarget CardEntity entity);
}
