package org.example.paymentsystem3.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AccountToAccountTransferRequestDto {

    @NotNull(message = "validation.transfer.sourceAccountId.notNull")
    private Long sourceAccountId;

    @NotNull(message = "validation.transfer.destinationAccountId.notNull")
    private Long destinationAccountId;

    @NotNull(message = "validation.transfer.amount.notNull")
    @DecimalMin(value = "0.01", message = "validation.transfer.amount.min")
    private BigDecimal amount;
}