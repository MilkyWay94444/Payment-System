package org.example.paymentsystem3.model.dto.response;

import lombok.Data;
import org.example.paymentsystem3.model.enums.SourceType;
import org.example.paymentsystem3.model.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponseDto {
    private Long id;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;
    private SourceType sourceType;
    private Long sourceId;
    private Long customerId;
    private TransactionStatus status;
}