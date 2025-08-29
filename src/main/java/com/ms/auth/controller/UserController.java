package com.ms.auth.controller;

import com.ms.auth.dto.request.InviteRequest;
import com.ms.auth.dto.request.UserRequest;
import com.ms.auth.dto.response.InviteResponse;
import com.ms.auth.dto.response.RegisterResponse;
import com.ms.auth.dto.response.UserResponse;
import com.ms.auth.exceptions.MissingFieldException;
import com.ms.auth.exceptions.RefreshTokenNotSetException;
import com.ms.auth.jwt.JWTService;
import com.ms.auth.service.interfaces.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor

public class UserController {
    private final UserService userService;
    private final JWTService jwtService;

    @PostMapping("/register")
    public RegisterResponse register(@RequestBody UserRequest request) {
        return userService.register(request);
    }

    @PutMapping("/setPassword")
    public UserResponse setPassword(@Valid @RequestBody UserRequest userRequest, @RequestHeader("Authorization") String registerToken) {
        String cutToken = registerToken.substring(7);

        if (jwtService.isRegisterTokenExpired(cutToken)) {
            throw new RuntimeException("Register  tokenin vaxtı keçib");
        }
        Long userId = jwtService.extractUserIdFromRegisterToken(cutToken);
        return userService.setPassword(userRequest, userId);
    }

    @PostMapping("/login")
    public UserResponse login(@RequestBody UserRequest request) {

        return userService.login(request);
    }

    @PostMapping("/refresh")
    public UserResponse refreshToken(@RequestHeader("Authorization") String refreshToken) {

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new MissingFieldException("Refresh token göndərilmədi");
        }
        String cutToken = refreshToken.substring(7);

        if (jwtService.isTokenValid(cutToken)) {
            throw new RefreshTokenNotSetException("Refresh tokenin vaxtı keçib");
        }
        Long userId = jwtService.extractUserId(cutToken);

        return userService.refresh(userId, cutToken);
    }

    @PutMapping("/updatePassword")
    public RegisterResponse updatePassword(@RequestBody UserRequest userRequest) {
        return userService.updatePassword(userRequest);
    }

    @PostMapping("/invite")
    public InviteResponse inviteUser(@RequestHeader("Authorization") String accessToken,
                                     @RequestBody InviteRequest request) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new MissingFieldException("Access token göndərilmədi");
        }

        String cutToken = accessToken.substring(7);
        if (jwtService.isTokenValid(cutToken)) {
            throw new RuntimeException("Tokenin vaxtı keçib və ya yanlışdır");
        }
        String inviterRole = jwtService.extractUserRole(cutToken);
        Long inviterId = jwtService.extractUserId(cutToken);

        return userService.inviteUser(inviterId, inviterRole, request);
    }

}
