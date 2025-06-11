package org.example.paymentsystem3.model.dto.response;

import lombok.Data;
import org.example.paymentsystem3.model.enums.CardStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CardResponseDto {
    private Long id;
    private String cardNumber;
    private BigDecimal balance;
    private LocalDateTime activationDate;
    private LocalDateTime expirationDate;
    private CardStatus status;
    private Long customerId;
    private LocalDateTime createdAt;
}
