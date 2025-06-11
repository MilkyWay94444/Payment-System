package org.example.paymentsystem3.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.paymentsystem3.model.enums.UserRole;
import org.example.paymentsystem3.model.enums.UserStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {

    private Long id;
    private String username;
    private UserRole role;
    private UserStatus status;
    private LocalDate registrationDate;
    private String userIdentifier;
    private LocalDateTime lastLoginDate;
}