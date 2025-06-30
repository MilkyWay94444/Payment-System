package org.example.paymentsystem3.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CardToAccountTransferRequestDto {

    @NotNull(message = "validation.transfer.sourceCardId.notNull")
    private Long sourceCardId;

    @NotNull(message = "validation.transfer.destinationAccountId.notNull")
    private Long destinationAccountId;

    @NotNull(message = "validation.transfer.amount.notNull")
    @DecimalMin(value = "0.01", message = "validation.transfer.amount.min")
    private BigDecimal amount;
}