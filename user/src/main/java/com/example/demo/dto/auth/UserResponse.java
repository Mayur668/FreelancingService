package com.example.demo.dto.auth;
import lombok.Data;

import java.util.UUID;

@Data
public class UserResponse {

    private UUID id;
    private String username;
    private String role;
}
