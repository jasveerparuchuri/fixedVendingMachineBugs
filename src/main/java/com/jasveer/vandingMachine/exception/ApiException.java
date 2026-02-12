package com.jasveer.vandingMachine.exception;

public class ApiException extends RuntimeException {
    public ApiException(String message) {
        super(message);
    }
}
