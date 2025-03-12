package com.ms.auth.dto.response;

import com.ms.auth.entity.RefreshToken;
import lombok.*;
import lombok.experimental.FieldDefaults;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponse {
    String accessToken;
    RefreshTokenResponse refreshTokenResponse;
}
