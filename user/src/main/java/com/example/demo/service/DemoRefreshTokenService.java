package com.example.demo.service;

import com.example.demo.entity.DemoRefreshToken;
import com.example.demo.entity.RefreshToken;
import com.example.demo.entity.UserEntity;
import com.example.demo.exception.InvalidCredentialException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.DemoRefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DemoRefreshTokenService {

    @Value("${jwt.refresh.expiration}")
    private Long refreshExpiration;

    private final DemoRefreshTokenRepository demoRefreshTokenRepository;
    public DemoRefreshToken createRefreshToken(UserEntity user)
    {
        demoRefreshTokenRepository.deleteByUser(user);

        DemoRefreshToken demoRefreshToken=new DemoRefreshToken();
        demoRefreshToken.setUser(user);
        demoRefreshToken.setToken(UUID.randomUUID().toString());
        demoRefreshToken.setExpiryDate(LocalDateTime.now().plusSeconds(refreshExpiration));

        return demoRefreshToken;
    }

    public DemoRefreshToken verifyExpiration(DemoRefreshToken refreshToken)
    {
        if(refreshToken.getExpiryDate().isBefore(LocalDateTime.now()))
        {
            throw new InvalidCredentialException("token expired");
        }

        return refreshToken;
    }
}
