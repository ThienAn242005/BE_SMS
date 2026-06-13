package com.example.sms.exception;

import lombok.Getter;

@Getter
public class StudentLockException extends RuntimeException {
    private final String errorCode;

    public StudentLockException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}