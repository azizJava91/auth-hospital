package com.ms.auth.exceptions;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvalidOtpCodeException extends RuntimeException {
    public InvalidOtpCodeException(String message) {
        super(message);
    }
}
