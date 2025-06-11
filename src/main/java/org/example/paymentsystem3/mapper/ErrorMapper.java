package org.example.paymentsystem3.mapper;

import org.example.paymentsystem3.model.dto.response.ErrorResponseDto;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ErrorMapper {

    public ErrorResponseDto createErrorResponse(String message, String errorCode, String path) {
        return new ErrorResponseDto(
                message,
                errorCode,
                LocalDateTime.now(),
                path
        );
    }

    public ErrorResponseDto createValidationError(String message, String path) {
        return createErrorResponse(message, "VALIDATION_ERROR", path);
    }

    public ErrorResponseDto createBusinessError(String message, String path) {
        return createErrorResponse(message, "BUSINESS_ERROR", path);
    }

    public ErrorResponseDto createAuthenticationError(String message, String path) {
        return createErrorResponse(message, "AUTHENTICATION_ERROR", path);
    }

    public ErrorResponseDto createAuthorizationError(String message, String path) {
        return createErrorResponse(message, "AUTHORIZATION_ERROR", path);
    }
}