package org.example.paymentsystem3.constants;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Лимиты для платежной системы
 */
@Component
public final class PaymentLimits {

    @Value("${application.payment-limits.min-card-balance}")
    private BigDecimal minCardBalance;

    @Value("${application.payment-limits.min-account-balance}")
    private BigDecimal minAccountBalance;

    @Value("${application.payment-limits.max-cards-per-customer}")
    private int maxCardsPerCustomer;

    @Value("${application.payment-limits.max-accounts-per-customer}")
    private int maxAccountsPerCustomer;

    @Value("${application.payment-limits.suspicious-monthly-limit}")
    private BigDecimal suspiciousMonthlyLimit;

    public BigDecimal getMinCardBalance() {
        return minCardBalance;
    }

    public BigDecimal getMinAccountBalance() {
        return minAccountBalance;
    }

    public int getMaxCardsPerCustomer() {
        return maxCardsPerCustomer;
    }

    public int getMaxAccountsPerCustomer() {
        return maxAccountsPerCustomer;
    }

    public BigDecimal getSuspiciousMonthlyLimit() {
        return suspiciousMonthlyLimit;
    }
}
