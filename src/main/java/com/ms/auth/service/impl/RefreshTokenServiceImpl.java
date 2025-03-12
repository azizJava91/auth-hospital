package com.ms.auth.service.impl;

import com.ms.auth.entity.RefreshToken;
import com.ms.auth.service.interfaces.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;



    @Override
    public RefreshToken create() {

        LocalDateTime expirationTime = LocalDateTime.now().plusDays(refreshTokenExpiration);

        return RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .expirationTime(expirationTime)
                .build();
    }



}
