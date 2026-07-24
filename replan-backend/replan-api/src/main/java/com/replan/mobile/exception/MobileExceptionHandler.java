package com.replan.mobile.exception;

import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Kept separate from com.replan.common.GlobalExceptionHandler so the
 * mobile feature package stays self-contained (see com.replan.mobile
 * package-info) — ResourceNotFoundException (404) is still handled by the
 * shared handler since both apps reuse that same exception type.
 */
@RestControllerAdvice
@Order(0)
public class MobileExceptionHandler {

    @ExceptionHandler(MobileUnauthenticatedException.class)
    public ResponseEntity<Map<String, String>> handleUnauthenticated(MobileUnauthenticatedException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(MobileForbiddenException.class)
    public ResponseEntity<Map<String, String>> handleForbidden(MobileForbiddenException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(MobileConflictException.class)
    public ResponseEntity<Map<String, String>> handleConflict(MobileConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(MobileValidationException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MobileValidationException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
