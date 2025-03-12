package com.ms.auth.service.interfaces;

import com.ms.auth.dto.request.RefreshRequest;
import com.ms.auth.dto.request.UserRequest;
import com.ms.auth.dto.response.UserResponse;
import com.ms.auth.entity.User;

public interface UserService {
    UserResponse register(UserRequest request);
    UserResponse verify(UserRequest request);

    UserResponse refresh(RefreshRequest request);
}
