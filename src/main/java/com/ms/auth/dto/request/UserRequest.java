package com.ms.auth.dto.request;

import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;


@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)

public class UserRequest {

    String phoneNumber;
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+=\\-{}\\[\\]:;\"'<>,.?/]).{8,}$",
            message = "Şifrə ən az 8 simvoldan ibarət olmalı, tərkibində böyük hərf, kiçik hərf, rəqəm və simvol olmalıdır"
    )
    String password;
    String email;
    String name;
    String surname;
    LocalDate birthDate;
    String fin;
    String about;
}
