package com.ms.auth.service.impl;

import com.ms.auth.dto.request.OtpRequest;
import com.ms.auth.dto.response.OtpResponse;
import com.ms.auth.entity.Otp;
import com.ms.auth.entity.User;
import com.ms.auth.enums.OtpStatus;
import com.ms.auth.enums.UserStatus;
import com.ms.auth.exceptions.*;
import com.ms.auth.repository.OtpRepository;
import com.ms.auth.repository.UserRepository;
import com.ms.auth.service.interfaces.OtpService;
import com.ms.auth.service.interfaces.SMSService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpServiceImpl implements OtpService {

    private final OtpRepository otpRepository;

    private final UserRepository userRepository;

    private final SMSService smsService;


    @Value("${otp.expiration-minutes}")
    private long expirationMinutes;

    public OtpResponse createOtp(Long userId) {

        User user = checkUserForFoundAndStatus(userId);

        String code = generateOtpCode();
        Otp otp = Otp.builder()
                .code(code)
                .status(OtpStatus.PENDING.name())
                .createdAt(LocalDateTime.now())
                .userId(userId)
                .build();

        otpRepository.save(otp);
        smsService.sendSms(user.getId());
        return OtpResponse.builder()
                .message("Otp uğurla göndərildi")
                .build();
    }

    @Override
    public OtpResponse verifyOtp(OtpRequest otpVerifyRequest, Long userId) {
        User user = checkUserForFoundAndStatus(userId);


        Otp otpLast = otpRepository.findTopByUserIdAndStatusOrderByCreatedAtDesc(userId, OtpStatus.PENDING.name());

        if (!otpVerifyRequest.getOtpCode().equals(otpLast.getCode())) {
            log.info("User sent wrong otp code");
            throw new InvalidOtpCodeException("Göndərdiyiniz Otp kodu yanlışdır");
        }


        LocalDateTime now = LocalDateTime.now();
        LocalDateTime otpExpiryTime = otpLast.getCreatedAt().plusMinutes(expirationMinutes);

        if (now.isAfter(otpExpiryTime)) {
            log.info("otp expired");
            throw new ExpiredOtpException("OTP müddəti bitmişdir. Zəhmət olmasa yenidən OTP alın.");
        }


        user.setStatus(UserStatus.OTP_VERIFIED.name());
        userRepository.save(user);

        List<Otp> otpList = otpRepository.findAllByUserIdAndStatus(user.getId(), OtpStatus.PENDING.name());
        otpList.forEach(otp ->
                otp.setStatus(otp.getId().equals(otpLast.getId()) ? OtpStatus.SUCCESS.name()
                        : OtpStatus.FAIL.name()));
        otpRepository.saveAll(otpList);
        return OtpResponse.builder()
                .message("Otp təstiqləmə uğurla başa çatdı")
                .build();
    }

    private String generateOtpCode() {
        Random random = new Random();
        int number = 100000 + random.nextInt(900000);
        return String.valueOf(number);
    }


    public User checkUserForFoundAndStatus(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("İstifadəçi mövcud deyil"));
        if (user.getStatus().equalsIgnoreCase(UserStatus.ACTIVE.name())) {
            return user;
        }
        if (!user.getStatus().equals(UserStatus.OTP_PENDING.name())) {
            throw new InvalidUserStatusException("OTP göndərilə bilməz, istifadəçi artıq doğrulanmış və ya uyğun vəziyyətdə deyil");
        }
        return user;
    }

}

