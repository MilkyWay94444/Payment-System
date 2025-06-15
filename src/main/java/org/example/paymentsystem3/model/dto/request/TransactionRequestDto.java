package org.example.paymentsystem3.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.paymentsystem3.model.enums.SourceType;

import java.math.BigDecimal;

@Data
public class TransactionRequestDto {

    @NotNull(message = "validation.transaction.amount.notNull")
    @DecimalMin(value = "0.01", message = "validation.transaction.amount.min")
    private BigDecimal amount;

    @NotNull(message = "validation.transaction.sourceType.notNull")
    private SourceType sourceType;

    @NotNull(message = "validation.transaction.sourceId.notNull")
    private Long sourceId;

    private SourceType destinationType;

    private Long destinationId;

    @NotNull(message = "validation.transaction.customerId.notNull")
    private Long customerId;
}
