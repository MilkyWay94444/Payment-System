package org.example.paymentsystem3.model.dto.update;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.paymentsystem3.model.enums.UserRole;
import org.example.paymentsystem3.model.enums.UserStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDto {

    @NotNull(message = "User ID is required")
    private Long id;

    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    // Password is optional during update
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private UserRole role;
    
    private UserStatus status;
}