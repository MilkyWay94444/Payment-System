package org.example.paymentsystem3.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.example.paymentsystem3.model.enums.CardStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CardRequestDto {

    @NotBlank(message = "validation.card.cardNumber.notBlank")
    @Size(min = 16, max = 16, message = "validation.card.cardNumber.size")
    private String cardNumber;

    @NotNull(message = "validation.card.balance.notNull")
    @DecimalMin(value = "0.0", inclusive = true, message = "validation.card.balance.min")
    private BigDecimal balance;

    @NotNull(message = "validation.card.activationDate.notNull")
    private LocalDateTime activationDate;

    @NotNull(message = "validation.card.expirationDate.notNull")
    private LocalDateTime expirationDate;

    @NotNull(message = "validation.card.status.notNull")
    private CardStatus status;
}