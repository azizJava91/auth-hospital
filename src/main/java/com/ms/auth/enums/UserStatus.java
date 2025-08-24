package com.ms.auth.enums;

import lombok.Getter;


@Getter
public enum UserStatus {
    OTP_PENDING,
    OTP_VERIFIED,
    ACTIVE,
    BLOCKED
}
