package com.paigeon.exception;

import java.io.Serializable;

public class InvalidTokenException extends RuntimeException implements Serializable {
    private static final long serialVersionUID = 3901170674888924329L;

    public InvalidTokenException(String message) {
        super(message);
    }

    public InvalidTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}

