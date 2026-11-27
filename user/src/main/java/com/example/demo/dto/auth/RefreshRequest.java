package com.example.demo.dto.auth;

import lombok.Data;

@Data
public class RefreshRequest {
    private String refreshToken;
}
