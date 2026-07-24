package com.replan.mobile.exception;

/** Raised for request-shape validation failures not already covered by Bean Validation (400). */
public class MobileValidationException extends RuntimeException {
    public MobileValidationException(String message) {
        super(message);
    }
}
