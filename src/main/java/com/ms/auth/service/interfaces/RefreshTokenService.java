package com.ms.auth.service.interfaces;

import com.ms.auth.entity.RefreshToken;
import com.ms.auth.entity.User;


public interface RefreshTokenService {

 RefreshToken createRefreshToken(User user);
}
