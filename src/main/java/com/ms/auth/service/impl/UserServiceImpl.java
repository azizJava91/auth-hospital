package com.ms.auth.service.impl;

import com.ms.auth.dto.request.InviteRequest;
import com.ms.auth.dto.request.UserRequest;
import com.ms.auth.dto.response.InviteResponse;
import com.ms.auth.dto.response.RegisterResponse;
import com.ms.auth.dto.response.UserResponse;
import com.ms.auth.entity.RefreshToken;
import com.ms.auth.entity.User;
import com.ms.auth.enums.UserRoles;
import com.ms.auth.enums.UserStatus;
import com.ms.auth.exceptions.*;
import com.ms.auth.jwt.JWTService;
import com.ms.auth.repository.RefreshTokenRepository;
import com.ms.auth.repository.UserRepository;
import com.ms.auth.service.interfaces.OtpService;
import com.ms.auth.service.interfaces.RefreshTokenService;
import com.ms.auth.service.interfaces.SMSService;
import com.ms.auth.service.interfaces.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    @Value("${jwt.access-token-expiration}")
    private Long ACCESS_TOKEN_EXPIRATION;

    @Value("${register.token-expiration}")
    private Long REGISTER_TOKEN_EXPIRATION;


    private final BCryptPasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JWTService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final OtpService otpService;
    private final SMSService smsService;

    @Transactional
    @Override
    public RegisterResponse register(UserRequest request) {
        if (request == null) {
            log.info("missing body error");
            throw new HttpMessageConversionException("Məlumatlar əksikdir!");
        }
        log.info("request from controller for register : {}", request);

        if (request.getPhoneNumber() == null || request.getName() == null ||
                request.getSurname() == null || request.getBirthDate() == null) {
            log.info("missing field error");
            throw new MissingFieldException("Mobil nömrə, ad, soyad, doğum tarixi boş ola bilməz");
        }

        boolean userIsUnderage = checkAge(request.getBirthDate());
        if (userIsUnderage) {
            log.info("user is under age");
            throw new UnderageException("İstifadəçi yaşı 18-dən kiçik ola bilməz");
        }

        User existingUser = userRepository.findByPhoneNumber(request.getPhoneNumber());
        if (existingUser != null) {
            if (UserStatus.ACTIVE.name().equalsIgnoreCase(existingUser.getStatus())) {
                log.info("user already exists");
                throw new UsernameAlreadyExistException(request.getPhoneNumber() + " nömrəsi ilə istifadəçi mövcuddur!!");
            }
            String role = existingUser.getRole();

            existingUser.setName(request.getName());
            existingUser.setSurname(request.getSurname());
            existingUser.setBirthDate(request.getBirthDate());
            existingUser.setCreatedAt(LocalDateTime.now());
            existingUser.setStatus(UserStatus.OTP_PENDING.name());
            existingUser.setRole(role == null || role.isBlank() ? UserRoles.USER.name() : role);
            existingUser.setAbout(request.getAbout());
            existingUser.setFin(request.getFin());
            userRepository.save(existingUser);
            log.info("updated existing user: {}", existingUser);
            String registerJwt = jwtService.generateRegisterToken(existingUser, REGISTER_TOKEN_EXPIRATION);
            return RegisterResponse.builder()
                    .registerToken(registerJwt)
                    .message("Qeydiyyat uğurludur (mövcud istifadəçi yeniləndi)")
                    .build();
        }
        User newUser = User.builder()
                .phoneNumber(request.getPhoneNumber())
                .password(UUID.randomUUID().toString())
                .name(request.getName())
                .surname(request.getSurname())
                .birthDate(request.getBirthDate())
                .createdAt(LocalDateTime.now())
                .role(UserRoles.USER.name())
                .status(UserStatus.OTP_PENDING.name())
                .about(request.getAbout())
                .fin(request.getFin())
                .build();
        userRepository.save(newUser);
        log.info("new user {}", newUser);
        String registerJwt = jwtService.generateRegisterToken(newUser, REGISTER_TOKEN_EXPIRATION);
        return RegisterResponse.builder()
                .registerToken(registerJwt)
                .message("Qeydiyyat uğurludur")
                .build();
    }


    @Override
    public UserResponse login(UserRequest request) {
        if (request == null) {
            log.info("missing body error");
            throw new HttpMessageConversionException("Məlumatlar əksikdir!");
        }
        log.info("request from controller for login : {}", request);
        if (request.getPhoneNumber() == null || request.getPassword() == null) {
            log.info("missing field error");
            throw new MissingFieldException("İstifadəçi adı, istifadəçi ID və şifrə boş ola bilməz");
        }

        User user = userRepository.findByPhoneNumberAndStatus(request.getPhoneNumber(), UserStatus.ACTIVE.name());
        log.info("user from repository  : {}", user);
        if (user == null) {
            log.info("user not found error");
            throw new UserNotFoundException(request.getPhoneNumber() + " nömrəsi ilə istifadəçi mövcud deyil və ya istifadəçi aktiv statusda deyil");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.info("wrong password error");
            throw new WrongPasswordException("İstifadəçi adı və ya şifrə yanlışdır");
        }

        String accessTokenJWT = jwtService.generateToken(user, ACCESS_TOKEN_EXPIRATION);

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        List<RefreshToken> refreshTokenList = user.getRefreshTokens();
        refreshTokenList.add(refreshToken);

        refreshToken.setUser(user);
        userRepository.save(user);

        return UserResponse.builder()
                .accessToken(accessTokenJWT)
                .refreshToken(refreshToken.getToken())
                .build();
    }

    @Override
    public UserResponse refresh(Long userId, String cutToken) {

        if (userId == null) {
            log.info("missing  field error ");
            throw new MissingFieldException("İstifadəçi İD  boş ola bilməz");
        }
        User user = userRepository.findByIdAndStatus(userId, UserStatus.ACTIVE.name());
        if (user == null) {
            log.info("user not found error");
            throw new UserNotFoundException("İstifadəçi mövcud deyil və ya istifadəçi aktiv statusda deyil");
        }

        RefreshToken refreshToken = refreshTokenRepository.findTopByUserIdOrderByCreatedAtDesc(userId);

        log.info("refresh token from repository : {}", refreshToken);

        if (refreshToken == null) {
            throw new RefreshTokenNotSetException("Token tapılmadı");
        }

        if (!refreshToken.getToken().equals(cutToken)) {
            throw new RefreshTokenNotSetException("Təqdim olunan token yeniləmə tokenləri sırasinda yoxdur");
        }

        String accessTokenJWT = jwtService.generateToken(user, ACCESS_TOKEN_EXPIRATION);


        return UserResponse.builder()
                .refreshToken(refreshToken.getToken())
                .accessToken(accessTokenJWT)
                .build();
    }

    @Override
    @Transactional
    public UserResponse setPassword(UserRequest userRequest, Long userId) {

        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("İstifadəçi mövcud deyil"));
        if (!user.getStatus().equals(UserStatus.OTP_VERIFIED.name())) {
            throw new InvalidUserStatusException("İstifadəçi şifrə təyin etmə mərhələsinə uyğun statusda deyil");
        }
        String hashedPassword = passwordEncoder.encode(userRequest.getPassword());
        user.setPassword(hashedPassword);
        user.setStatus(UserStatus.ACTIVE.name());

        return UserResponse.builder()
                .message("Şifrə təyin edildi, hesabınız aktivləşdi")
                .build();
    }

    @Override
    public RegisterResponse updatePassword(UserRequest userRequest) {
        if (userRequest.getPhoneNumber() == null) {
            throw new MissingFieldException("Telefon nömrəsi boş ola bilməz");
        }

        User user = userRepository.findByPhoneNumber(userRequest.getPhoneNumber());

        if (user == null) {
            throw new UserNotFoundException("İstifadəçi mövcud deyil");
        }

        otpService.createOtp(user.getId());
        String registerJwt = jwtService.generateRegisterToken(user, REGISTER_TOKEN_EXPIRATION);
        return RegisterResponse.builder()
                .registerToken(registerJwt)
                .message("Otp göndərildi")
                .build();
    }

    @Override
    public InviteResponse inviteUser(Long inviterId, String inviterRole, InviteRequest request) {

        User inviterUser = userRepository.findByIdAndStatus(inviterId, UserStatus.ACTIVE.name());
        if (inviterUser == null) {
            throw new UserNotFoundException("İstifadəçi mövcud deyil");
        }

        if (inviterRole.equals(UserRoles.BOSS.name())) {
            if (!request.getRole().equals(UserRoles.SUPER_ADMIN.name())) {
                throw new InvalidUserStatusException("Boss yalnız super admin dəvət edə bilər!");
            }
        } else if (inviterRole.equals(UserRoles.SUPER_ADMIN.name())) {
            if (!(request.getRole().equals(UserRoles.ADMIN.name()) ||
                    request.getRole().equals(UserRoles.DOCTOR.name()))) {
                throw new InvalidUserStatusException("Super admin yalnız admin və ya doktor dəvət edə bilər!");
            }
        } else if (inviterRole.equals(UserRoles.ADMIN.name())) {
            if (!request.getRole().equals(UserRoles.DOCTOR.name())) {
                throw new InvalidUserStatusException("Admin yalnız doktor dəvət edə bilər!");
            }
        } else {
            throw new InvalidUserStatusException("Bu əməliyyatı etmək üçün səlahiyyətiniz yoxdur!");
        }


        User existingUser = userRepository.findByPhoneNumber(request.getPhoneNumber());
        if (existingUser != null) {
            throw new UsernameAlreadyExistException("Bu nömrə ilə istifadəçi artıq mövcuddur!");
        }


        User invitedUser = User.builder()
                .phoneNumber(request.getPhoneNumber())
                .role(request.getRole())
                .status(UserStatus.INVITED.name())
                .password(UUID.randomUUID().toString())
                .name("default")
                .surname("default")
                .birthDate(LocalDate.of(1900, 1, 1))
                .about("default")
                .createdAt(LocalDateTime.now())
                .fin("default")
                .build();
        userRepository.save(invitedUser);

        String smsMessage = "Siz " + inviterUser.getName() + " " + inviterUser.getSurname()+" terefinden " + invitedUser.getRole() + " olaraq devet edilmisiniz. Zehmet olmasa qeydiyyatinizi tamamlayin";

//        smsService.sendInviteLinkSms(request.getPhoneNumber(), smsMessage);

        return InviteResponse.builder()
                .message("Success")
                .invitedBy(inviterUser.getName() + " " + inviterUser.getSurname())
                .inviterRole(inviterRole)
                .invitedRole(invitedUser.getRole())
                .invitedPhoneNumber(invitedUser.getPhoneNumber())
                .build();
    }


    public boolean checkAge(LocalDate birthDate) {
        LocalDate today = LocalDate.now();
        Period age = Period.between(birthDate, today);
        return age.getYears() < 18;
    }
}
