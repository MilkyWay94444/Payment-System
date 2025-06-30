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


    CustomerResponseDto toResponseDTO(CustomerEntity entity);

}


