package org.example.paymentsystem3.constants;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public final class SchedulerConstants {

    @Value("${application.scheduler.payment-processing-cron}")
    private String paymentProcessingCron;

    public String getPaymentProcessingCron() {
        return paymentProcessingCron;
    }
}
