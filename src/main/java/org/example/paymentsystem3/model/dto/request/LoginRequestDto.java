package org.example.paymentsystem3.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequestDto {
    @NotBlank(message = "validation.login.username.notBlank")
    private String username;

    @NotBlank(message = "validation.login.password.notBlank")
    private String password;
}