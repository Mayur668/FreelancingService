package com.example.demo.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {

    private String token;
    //now we are storing refreshToken in cookies not in javascript
    //private String refreshToken;
}
