package org.example.paymentsystem3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PaymentSystem3Application {

    public static void main(String[] args) {
        SpringApplication.run(PaymentSystem3Application.class, args);
    }

}
