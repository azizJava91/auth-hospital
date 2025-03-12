package com.ms.auth.service.impl;

import com.ms.auth.dto.request.RefreshRequest;
import com.ms.auth.dto.request.UserRequest;
import com.ms.auth.dto.response.RefreshTokenResponse;
import com.ms.auth.dto.response.UserResponse;
import com.ms.auth.entity.RefreshToken;
import com.ms.auth.entity.User;
import com.ms.auth.exceptions.*;
import com.ms.auth.jwt.JWTService;
import com.ms.auth.repository.RefreshTokenRepository;
import com.ms.auth.repository.UserRepository;
import com.ms.auth.service.interfaces.RefreshTokenService;
import com.ms.auth.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {


    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JWTService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenRepository refreshTokenRepository;

    public UserResponse register(UserRequest request) {
        log.info("request from controller for register : {}", request);
        User user = userRepository.findByUsername(request.getUsername());
        log.info("user from repository : {}", user);
        if (user != null) {
            log.info("user already exist error");
            throw new UsernameAlreadyExistException(request.getUsername() + " adı ilə istifadəçi mövcuddur!!");
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        RefreshToken refreshToken = refreshTokenService.create();

        User newUser = User.builder()
                .username(request.getUsername())
                .password(hashedPassword)
                .build();

        refreshToken.setUser(newUser);
        newUser.setRefreshTokens(Collections.singletonList(refreshToken));
        userRepository.save(newUser);

        String jwtToken = jwtService.generateToken(newUser);

        RefreshTokenResponse refreshTokenResponse = RefreshTokenResponse.builder()
                .tokenUUID(refreshToken.getToken())
                .expirationTime(refreshToken.getExpirationTime())
                .build();
        return UserResponse.builder()
                .accessToken(jwtToken)
                .refreshTokenResponse(refreshTokenResponse)
                .build();
    }

    public UserResponse verify(UserRequest request) {
        log.info("request from controller for login : {}", request);
        if (request.getUsername() == null || request.getPassword() == null) {
            log.info("missing field error");
            throw new MissingFieldException("İstifadəçi adı və şifrə boş ola bilməz");
        }

        User user = userRepository.findByUsername(request.getUsername());
        log.info("user from repository  : {}", user);
        if (user == null) {
            log.info("user not found error");
            throw new UserNotFoundException(request.getUsername() + " adı ilə istifadəçi mövcud deyil");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.info("wrong password error");
            throw new WrongPasswordException("İstifadəçi adı və ya şifrə yanlışdır");
        }

        String jwtToken = jwtService.generateToken(user);

        RefreshToken refreshToken = refreshTokenService.create();

        List<RefreshToken> refreshTokenList = user.getRefreshTokens();
        refreshTokenList.add(refreshToken);

        refreshToken.setUser(user);
        userRepository.save(user);

        RefreshTokenResponse refreshTokenResponse = RefreshTokenResponse.builder()
                .tokenUUID(refreshToken.getToken())
                .expirationTime(refreshToken.getExpirationTime())
                .build();

        return UserResponse.builder()
                .accessToken(jwtToken)
                .refreshTokenResponse(refreshTokenResponse)
                .build();
    }

    @Override
    public UserResponse refresh(RefreshRequest request) {
        log.info("request from controller for refresh : {}", request);

        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getTokenUUID());

        log.info("refresh token from repository : {}", refreshToken);

        if (request.getTokenUUID() == null || refreshToken == null) {
            throw new RefreshTokenNotSetException("Token tapılmadı");
        }


        if (refreshToken.getExpirationTime().isBefore(LocalDateTime.now())) {
            throw new RefreshTokenExpiredException("Token müddəti bitmişdir");
        }

        User user = userRepository.findByRefreshTokenId(refreshToken.getId());
        log.info(" user from repository :  {}", user);

        if (user == null) {
            throw new UserNotFoundException("İstifadəçi mövcud deyil");
        }

        String jwtToken = jwtService.generateToken(user);

        RefreshTokenResponse refreshTokenResponse = RefreshTokenResponse.builder()
                .tokenUUID(refreshToken.getToken())
                .expirationTime(refreshToken.getExpirationTime())
                .build();

        return UserResponse.builder()
                .accessToken(jwtToken)
                .refreshTokenResponse(refreshTokenResponse)
                .build();
    }


}
