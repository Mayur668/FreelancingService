package com.example.demo.dto.auth;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class DemoApiResponse<T> {

    private boolean success;
    private String message;
    private T Data;
    private LocalDateTime localDateTime;
}