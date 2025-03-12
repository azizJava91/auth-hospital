package com.ms.auth.controller;

import com.ms.auth.dto.request.RefreshRequest;
import com.ms.auth.dto.request.UserRequest;
import com.ms.auth.dto.response.UserResponse;
import com.ms.auth.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/user")
@RequiredArgsConstructor

public class UserController {
    private final UserService userService;




    @PostMapping("/register")
    public UserResponse register(@RequestBody UserRequest request) {
        return userService.register(request);
    }

    @PostMapping("/login")
    public UserResponse login(@RequestBody UserRequest request) {
        return userService.verify(request);
    }

    @PostMapping("/refresh")
    public ResponseEntity<UserResponse> refresh(@RequestBody RefreshRequest request) {
        return ResponseEntity.ok().body(userService.refresh(request));
    }

}
