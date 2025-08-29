package com.ms.auth.controller;

import com.ms.auth.dto.request.OtpRequest;
import com.ms.auth.dto.response.OtpResponse;
import com.ms.auth.jwt.JWTService;
import com.ms.auth.service.interfaces.OtpService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/otp")
@RequiredArgsConstructor

public class OtpController {
    private final OtpService otpService;
private final JWTService jwtService;
    @PostMapping("/createAndSend")
    public OtpResponse createOtp(@RequestHeader("Authorization") String registerToken) {
        System.err.println("reg token "+registerToken);
        String cutToken = registerToken.substring(7);
        System.err.println("cuttoken "+cutToken);
        if (jwtService.isRegisterTokenExpired(cutToken)) {
            throw new RuntimeException("Register  tokenin vaxtı keçib");
        }
        Long userId = jwtService.extractUserIdFromRegisterToken(cutToken);
        return otpService.createOtp(userId);
    }




    @PostMapping("/verify")
    public OtpResponse verifyOtp(@RequestBody OtpRequest otpVerifyRequest, @RequestHeader("Authorization") String registerToken) {
        String cutToken = registerToken.substring(7);

        if (jwtService.isRegisterTokenExpired(cutToken)) {
            throw new RuntimeException("Register  tokenin vaxtı keçib");
        }
        Long userId = jwtService.extractUserIdFromRegisterToken(cutToken);
        return otpService.verifyOtp(otpVerifyRequest, userId);
    }

}