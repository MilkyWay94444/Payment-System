package org.example.paymentsystem3.model.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CustomerRequestDto {
    @NotBlank(message = "validation.customer.firstName.notBlank")
    private String firstName;

    @NotBlank(message = "validation.customer.lastName.notBlank")
    private String lastName;

    @NotBlank(message = "validation.customer.finCode.notBlank")
    @Size(min = 7, max = 7, message = "validation.customer.finCode.size")
    private String finCode;

    @Min(value = 18, message = "validation.customer.age.min")
    private int age;

    @NotBlank(message = "validation.customer.username.notBlank")
    @Size(min = 3, max = 50, message = "validation.customer.username.size")
    private String username;

    @NotBlank(message = "validation.customer.password.notBlank")
    @Size(min = 6, message = "validation.customer.password.min")
    private String password;
}