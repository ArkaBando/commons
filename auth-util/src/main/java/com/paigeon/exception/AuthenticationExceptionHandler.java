package com.paigeon.exception;

import com.paigeon.model.Error;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class AuthenticationExceptionHandler {
    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<String> handleInvalidIdTokenException(InvalidTokenException ex) {
        Error error = new Error();
        error.setName("Unathorized");
        error.setMessage(ex.getMessage());
        return new ResponseEntity<>(error.toString(), HttpStatus.UNAUTHORIZED);
    }
}
