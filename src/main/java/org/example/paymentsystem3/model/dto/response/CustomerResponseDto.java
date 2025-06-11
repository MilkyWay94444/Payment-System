package org.example.paymentsystem3.model.dto.response;

import lombok.Data;

@Data
public class CustomerResponseDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String finCode;
    private int age;
}
