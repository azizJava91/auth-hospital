package com.ms.auth.exceptions;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefreshTokenExpiredException extends RuntimeException {

    public RefreshTokenExpiredException(String message){
        super(message);
    }
}
