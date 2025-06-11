package org.example.paymentsystem3.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ErrorResponseDto {
    private String message;
    private String errorCode;
    private LocalDateTime timestamp;
    private String path;
}