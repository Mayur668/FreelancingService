package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ApiResponse<T> {

    private boolean success;
    private String  message;

    private T data;
    private LocalDateTime timeStamp;

    public ApiResponse(boolean success, String message, T data)
    {
        this.success=success;
        this.message=message;
        this.data=data;
        this.timeStamp=LocalDateTime.now();
    }

}
