package com.example.demo.dto.auth;
import lombok.Data;
@Data
public class RegisterRequest {
    private String userName;
    private String password;
    private String role;
}