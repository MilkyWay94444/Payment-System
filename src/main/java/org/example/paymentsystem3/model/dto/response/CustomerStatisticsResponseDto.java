package org.example.paymentsystem3.model.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * Статистика по клиентам
 */
@Data
@Builder
public class CustomerStatisticsResponseDto {
    private Long totalCustomers;
    private Long activeCustomers;
    private Long suspiciousCustomers;
    private Long newCustomers;
}
