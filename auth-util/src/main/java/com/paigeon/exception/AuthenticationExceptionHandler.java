package com.paigeon.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class AuthenticationExceptionHandler {
    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<String> handleInvalidIdTokenException(InvalidTokenException ex) {
        return new ResponseEntity<>(ex.toString(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(InvalidHandleException.class)
    public ResponseEntity<String> handleInvalidHandleException(InvalidHandleException ex) {
        return new ResponseEntity<>(ex.toString(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(InvalidDataOfBirthException.class)
    public ResponseEntity<String> handleInvalidDataOfBirthException(InvalidDataOfBirthException ex) {
        return new ResponseEntity<>(ex.toString(), HttpStatus.UNAUTHORIZED);
    }
}
