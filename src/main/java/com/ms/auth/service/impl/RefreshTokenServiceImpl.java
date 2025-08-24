package com.ms.auth.service.impl;

import com.ms.auth.entity.RefreshToken;
import com.ms.auth.entity.User;
import com.ms.auth.jwt.JWTService;
import com.ms.auth.service.interfaces.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final JWTService jwtService;
    @Value("${jwt.refresh-token-expiration}")
    private Long REFRESH_TOKEN_EXPIRATION_SECONDS;


    @Override
    public RefreshToken createRefreshToken(User user) {


        return RefreshToken.builder()
                .token(jwtService.generateToken(user, REFRESH_TOKEN_EXPIRATION_SECONDS))
                .createdAt(LocalDateTime.now())
                .build();
    }
}
