package org.example.paymentsystem3.model.dto.update;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.paymentsystem3.model.enums.CardStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CardUpdateDto {

    @NotNull(message = "validation.card.id.notNull")
    private Long id;

    @DecimalMin(value = "0.0", message = "validation.card.balance.min")
    private BigDecimal balance;

    private LocalDateTime activationDate;

    private LocalDateTime expirationDate;

    private CardStatus status;
}