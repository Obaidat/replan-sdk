package com.replan.mobile.exception;

/**
 * Raised when the mobile auth stub (X-Customer-Id header — see
 * MobileAuthContext) is missing or doesn't resolve to a real customer.
 *
 * <p>This is a deliberate stand-in for real customer authentication, which
 * doesn't exist in this backend yet (only Employee/JWT auth does). Swap the
 * header read in MobileAuthContext for JWT-derived identity once customer
 * login is built; every controller here already depends only on
 * MobileAuthContext, not the header directly.
 */
public class MobileUnauthenticatedException extends RuntimeException {
    public MobileUnauthenticatedException(String message) {
        super(message);
    }
}
