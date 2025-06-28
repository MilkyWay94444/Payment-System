package org.example.paymentsystem3.exception;

import lombok.RequiredArgsConstructor;
import org.example.paymentsystem3.mapper.ErrorMapper;
import org.example.paymentsystem3.model.dto.response.ErrorResponseDto;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final ErrorMapper errorMapper;
    private final MessageSource messageSource;

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponseDto> handleBusinessException(
            BusinessException ex, WebRequest request) {

        String localizedMessage = getMessage(ex.getMessage());
        ErrorResponseDto error = errorMapper.createBusinessError(
                localizedMessage,
                request.getDescription(false)
        );
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(CardException.class)
    public ResponseEntity<ErrorResponseDto> handleCardException(
            CardException ex, WebRequest request) {

        String localizedMessage = getMessage(ex.getMessage());
        ErrorResponseDto error = errorMapper.createBusinessError(
                localizedMessage,
                request.getDescription(false)
        );
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(AccountException.class)
    public ResponseEntity<ErrorResponseDto> handleAccountException(
            AccountException ex, WebRequest request) {

        String localizedMessage = getMessage(ex.getMessage());
        ErrorResponseDto error = errorMapper.createBusinessError(
                localizedMessage,
                request.getDescription(false)
        );
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(TransactionException.class)
    public ResponseEntity<ErrorResponseDto> handleTransactionException(
            TransactionException ex, WebRequest request) {

        String localizedMessage = getMessage(ex.getMessage());
        ErrorResponseDto error = errorMapper.createBusinessError(
                localizedMessage,
                request.getDescription(false)
        );
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ErrorResponseDto> handleAuthException(
            AuthException ex, WebRequest request) {

        String localizedMessage = getMessage(ex.getMessage());
        ErrorResponseDto error = errorMapper.createAuthenticationError(
                localizedMessage,
                request.getDescription(false)
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(CustomerException.class)
    public ResponseEntity<ErrorResponseDto> handleCustomerException(
            CustomerException ex, WebRequest request) {

        String localizedMessage = getMessage(ex.getMessage());
        ErrorResponseDto error = errorMapper.createBusinessError(
                localizedMessage,
                request.getDescription(false)
        );
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(UserException.class)
    public ResponseEntity<ErrorResponseDto> handleUserException(
            UserException ex, WebRequest request) {

        String localizedMessage = getMessage(ex.getMessage());
        ErrorResponseDto error = errorMapper.createBusinessError(
                localizedMessage,
                request.getDescription(false)
        );
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponseDto> handleBadCredentials(
            BadCredentialsException ex, WebRequest request) {

        String message = getMessage("auth.credentials.invalid");
        ErrorResponseDto error = errorMapper.createAuthenticationError(
                message,
                request.getDescription(false)
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleUsernameNotFound(
            UsernameNotFoundException ex, WebRequest request) {

        String message = getMessage("auth.user.notFound");
        ErrorResponseDto error = errorMapper.createAuthenticationError(
                message,
                request.getDescription(false)
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = getMessage(error.getDefaultMessage());
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGeneralException(
            Exception ex, WebRequest request) {

        ErrorResponseDto error = errorMapper.createErrorResponse(
                "Internal server error",
                "INTERNAL_ERROR",
                request.getDescription(false)
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    private String getMessage(String key) {
        try {
            return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
        } catch (Exception e) {
            return key; // Возвращаем ключ, если перевод не найден
        }
    }
}
