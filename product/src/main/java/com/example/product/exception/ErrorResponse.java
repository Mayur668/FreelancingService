package com.example.product.exception;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ErrorResponse {
    private final LocalDateTime timeStamp=LocalDateTime.now();
    private final int status;
    private final String error;
    private final String message;
    private final String path;
}
