package com.ms.auth.service.interfaces;

import com.ms.auth.dto.request.OtpRequest;
import com.ms.auth.dto.response.OtpResponse;

public interface OtpService {
    OtpResponse createOtp(Long userId);

    OtpResponse verifyOtp(OtpRequest otpRequest, Long userId);

}
