package com.example.ordermanagement.exception;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorDetails {

    private LocalDateTime timestamp;

    private String message;

    private String details;

    private Map<String, String> validationErrors;
}
