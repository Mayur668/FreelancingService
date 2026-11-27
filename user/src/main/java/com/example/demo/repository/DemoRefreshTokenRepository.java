package com.example.demo.repository;

import com.example.demo.entity.DemoRefreshToken;
import com.example.demo.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DemoRefreshTokenRepository extends JpaRepository<DemoRefreshToken, UUID> {

    Optional<DemoRefreshToken> findByToken(String refreshToken);
    void deleteByUser(UserEntity user);
}
