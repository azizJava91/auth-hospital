package com.ms.auth.exceptions;


import lombok.*;

@Getter
@Setter
public class UsernameAlreadyExistException extends RuntimeException{

    public UsernameAlreadyExistException(String message){
       super(message);
    }
}
