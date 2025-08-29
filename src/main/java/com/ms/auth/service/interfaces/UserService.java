package com.ms.auth.service.interfaces;

import com.ms.auth.dto.request.InviteRequest;
import com.ms.auth.dto.request.UserRequest;
import com.ms.auth.dto.response.InviteResponse;
import com.ms.auth.dto.response.RegisterResponse;
import com.ms.auth.dto.response.UserResponse;


public interface UserService {
    RegisterResponse register(UserRequest request);
    UserResponse login(UserRequest request);

    UserResponse refresh( Long userId, String cutToken);

    UserResponse setPassword(UserRequest userRequest, Long userId);

    RegisterResponse updatePassword(UserRequest userRequest);

    InviteResponse inviteUser(Long inviterId, String inviterRole, InviteRequest request);
}
