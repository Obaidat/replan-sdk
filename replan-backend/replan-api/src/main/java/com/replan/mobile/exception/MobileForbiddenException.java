package com.replan.mobile.exception;

/** Raised when the authenticated customer doesn't own the resource requested (IDOR guard). */
public class MobileForbiddenException extends RuntimeException {
    public MobileForbiddenException(String message) {
        super(message);
    }
}
