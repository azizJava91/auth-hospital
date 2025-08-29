package com.ms.auth.service.impl;

import com.ms.auth.entity.Otp;
import com.ms.auth.entity.User;
import com.ms.auth.enums.OtpStatus;
import com.ms.auth.exceptions.*;
import com.ms.auth.feign.MsmFeign;
import com.ms.auth.repository.OtpRepository;
import com.ms.auth.repository.UserRepository;
import com.ms.auth.service.interfaces.SMSService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
@Slf4j
public class SMSServiceImpl implements SMSService {

    private final UserRepository userRepository;
    private final OtpRepository otpRepository;

    private final MsmFeign msmFeign;

    @Value("${msm.api.username}")
    private String username;

    @Value("${msm.api.apikey}")
    private String apikey;

    @Value("${msm.api.sendername}")
    private String sendername;

    @Value("${otp.expiration-minutes}")
    private long expirationMinutes;

    @Override
    public void sendSms(Long userId) {

        if (userId == null) {
            log.info("error: user ID is blank");
            throw new MissingFieldException("İstifadəçi İD boş göndərilə bilməz");
        }

        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("İstifadəçi mövcud deyil"));
        String number = user.getPhoneNumber();

        Otp otp = otpRepository.findTopByUserIdAndStatusOrderByCreatedAtDesc(userId, OtpStatus.PENDING.name());

        if (otp == null) {
            log.info("There are not otp with cases latest  and otp pending status");
            throw new ResourceNotFoundException("Şərtlərə uyğun OTP tapılmadı");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime otpExpiryTime = otp.getCreatedAt().plusMinutes(expirationMinutes);

        if (now.isAfter(otpExpiryTime)) {
            log.info("otp expired");
            throw new ExpiredOtpException("OTP müddəti bitmişdir. Zəhmət olmasa yenidən OTP alın.");
        }


        String text = "Qeydiyyat kodunuz: " + otp.getCode();

        String msmResponse = msmFeign.sendSms(username, apikey, number, sendername, text);
        log.info("response from MSM:  {} ", msmResponse);

        if (!msmResponse.startsWith("errno=100")) {
            throw new MsmTransactionException("Otp gondərilən zaman xəta baş verdi");
        }
    }

    @Override
    public void sendInviteLinkSms(String phoneNumber, String inviteSms) {
        String msmResponse = msmFeign.sendSms(username, apikey, phoneNumber, sendername, inviteSms);
        System.err.println(msmResponse);
    }
}
