package org.example.paymentsystem3.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.example.paymentsystem3.model.enums.AccountStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AccountRequestDto {

    @NotBlank(message = "validation.account.accountNumber.notBlank")
    @Size(min = 20, max = 20, message = "validation.account.accountNumber.size")
    private String accountNumber;

    @NotNull(message = "validation.account.balance.notNull")
    @DecimalMin(value = "0.0", inclusive = true, message = "validation.account.balance.min")
    private BigDecimal balance;

    @NotNull(message = "validation.account.activationDate.notNull")
    private LocalDateTime activationDate;

    @NotNull(message = "validation.account.expirationDate.notNull")
    private LocalDateTime expirationDate;

    @NotNull(message = "validation.account.status.notNull")
    private AccountStatus accountStatus;
}