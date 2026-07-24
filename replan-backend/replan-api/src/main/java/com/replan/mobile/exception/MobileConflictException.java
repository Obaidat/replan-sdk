package com.replan.mobile.exception;

/** Raised when a request is well-formed but the target isn't in a state that allows it (409). */
public class MobileConflictException extends RuntimeException {
    public MobileConflictException(String message) {
        super(message);
    }
}
