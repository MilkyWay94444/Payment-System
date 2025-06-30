package org.example.paymentsystem3.mapper;

import org.example.paymentsystem3.model.dto.request.TransactionRequestDto;
import org.example.paymentsystem3.model.dto.response.TransactionResponseDto;
import org.example.paymentsystem3.model.entity.TransactionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {


    @Mapping(source = "customer.id", target = "customerId")
    @Mapping(source = "transactionStatus", target = "status")
    TransactionResponseDto toResponseDTO(TransactionEntity entity);
}
