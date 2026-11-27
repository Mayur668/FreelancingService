package com.example.demo.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
//@NoArgsConstructor
public class ErrorResponse {
    private final LocalDateTime timeStamp=LocalDateTime.now();
    private final int status;
    private final String error;
    private final String message;
    private final String path;
}
