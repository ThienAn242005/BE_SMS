package com.example.sms.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StudentLockException.class)
    public ResponseEntity<Map<String, Object>> handleStudentLock(StudentLockException ex) {
        Map<String, Object> map = new HashMap<>();
        map.put("error", ex.getErrorCode());
        map.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(map);
    }
}