package org.example.paymentsystem3.model.dto.response;

import lombok.Data;
import org.example.paymentsystem3.model.enums.AccountStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AccountResponseDto {
    private Long id;
    private String accountNumber;
    private BigDecimal balance;
    private LocalDateTime activationDate;
    private LocalDateTime expirationDate;
    private AccountStatus accountStatus;
    private Long customerId;
    private LocalDateTime createdAt;
}