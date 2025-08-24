package com.ms.auth.jwt;

import lombok.Data;

@Data
public class AlgoPrincipal {

    private final Long userId;
    private final String phoneNumber;
}
