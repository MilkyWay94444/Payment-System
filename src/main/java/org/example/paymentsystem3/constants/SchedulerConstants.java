package org.example.paymentsystem3.constants;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Getter
@Component
public final class SchedulerConstants {

    @Value("${application.scheduler.payment-processing-cron}")
    private String paymentProcessingCron;


}
