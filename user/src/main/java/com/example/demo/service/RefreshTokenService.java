package com.example.demo.service;

import com.example.demo.entity.RefreshToken;
import com.example.demo.entity.UserEntity;
import com.example.demo.exception.InvalidCredentialException;
import com.example.demo.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class RefreshTokenService {
    @Value("${jwt.refresh.expiration}")
    private Long refreshExpiration;

    @Autowired
    private RefreshTokenRepository repository;

    public RefreshToken createRefreshToken(UserEntity user)
    {
        repository.deleteByUser(user);
        RefreshToken refreshToken=new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(LocalDateTime.now().plusSeconds(refreshExpiration));

        return repository.save(refreshToken);
    }

    public RefreshToken verifyExpiration(RefreshToken token)
    {
        if(token.getExpiryDate().isBefore(LocalDateTime.now()))
        {
            repository.delete(token);
            throw new InvalidCredentialException("Refresh token expired");
        }
        return token;
    }
}
