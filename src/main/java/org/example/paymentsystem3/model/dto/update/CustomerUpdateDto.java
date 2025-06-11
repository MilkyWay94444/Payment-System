package org.example.paymentsystem3.model.dto.update;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CustomerUpdateDto {

    @NotNull(message = "validation.customer.id.notNull")
    private Long id;

    @NotBlank(message = "validation.customer.firstName.notBlank")
    private String firstName;

    @NotBlank(message = "validation.customer.lastName.notBlank")
    private String lastName;

    @Min(value = 18, message = "validation.customer.age.min")
    private int age;
}