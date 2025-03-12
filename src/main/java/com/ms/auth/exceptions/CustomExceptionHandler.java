package com.ms.auth.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class CustomExceptionHandler {

    @ExceptionHandler(UsernameAlreadyExistException.class)
    public ResponseEntity<ResponseException> handleUsernameNotFound(UsernameAlreadyExistException ex) {
        ResponseException responseException=ResponseException.builder()
                .error("User already exists")
                .message(ex.getMessage())
                .timeStamp(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .build();
        return new ResponseEntity<>(responseException, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(MissingFieldException.class)
    public ResponseEntity<ResponseException> handleUsernameNotFound(MissingFieldException ex) {
        ResponseException responseException=ResponseException.builder()
                .error("Missed required fields")
                .message(ex.getMessage())
                .timeStamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .build();
        return new ResponseEntity<>(responseException, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ResponseException> handleUsernameNotFound(UserNotFoundException ex) {
        ResponseException responseException=ResponseException.builder()
                .error("User not found")
                .message(ex.getMessage())
                .timeStamp(LocalDateTime.now())
                .status(HttpStatus.NOT_FOUND.value())
                .build();
        return new ResponseEntity<>(responseException, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(WrongPasswordException.class)
    public ResponseEntity<ResponseException> handleUsernameNotFound(WrongPasswordException ex) {
        ResponseException responseException=ResponseException.builder()
                .error("Wrong password")
                .message(ex.getMessage())
                .timeStamp(LocalDateTime.now())
                .status(HttpStatus.UNAUTHORIZED.value())
                .build();
        return new ResponseEntity<>(responseException, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(RefreshTokenNotSetException.class)
    public ResponseEntity<ResponseException> handleUsernameNotFound(RefreshTokenNotSetException ex) {
        ResponseException responseException=ResponseException.builder()
                .error("Refresh token not found")
                .message(ex.getMessage())
                .timeStamp(LocalDateTime.now())
                .status(HttpStatus.UNAUTHORIZED.value())
                .build();
        return new ResponseEntity<>(responseException, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(RefreshTokenExpiredException.class)
    public ResponseEntity<ResponseException> handleUsernameNotFound(RefreshTokenExpiredException ex) {
        ResponseException responseException=ResponseException.builder()
                .error("Refresh token is expired")
                .message(ex.getMessage())
                .timeStamp(LocalDateTime.now())
                .status(HttpStatus.UNAUTHORIZED.value())
                .build();
        return new ResponseEntity<>(responseException, HttpStatus.UNAUTHORIZED);
    }

}
