package org.example.paymentsystem3.constants;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Константы валют для платежной системы
 */
@Component
public final class CurrencyConstants {

    @Value("${application.currency.azn}")
    private String currencyAzn;

    @Value("${application.currency.manat}")
    private String currencyManat;

    public String getCurrencyAzn() {
        return currencyAzn;
    }

    public String getCurrencyManat() {
        return currencyManat;
    }
}
