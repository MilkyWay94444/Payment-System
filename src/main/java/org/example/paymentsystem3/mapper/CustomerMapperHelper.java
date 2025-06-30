package org.example.paymentsystem3.mapper;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapperHelper {

    private final PasswordEncoder passwordEncoder;

    public CustomerMapperHelper(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }


    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }


    public boolean matchesPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
