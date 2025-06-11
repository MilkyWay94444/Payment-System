package org.example.paymentsystem3.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtProperties {
    private String secret = "mySecretKey12345678901234567890123456789012345678901234567890";
    private Long expiration = 86400000L; // 24 hours
}