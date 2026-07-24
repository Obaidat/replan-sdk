package com.replan.mobile.util;

/**
 * Values shared across the mobile feature that aren't derived from stored
 * data — see individual usages for why each is a constant rather than a
 * column (no currency column on Loan/CustomerAccount; no SLA-tracking data
 * for review turnaround).
 */
public final class MobileConstants {

    private MobileConstants() {
    }

    public static final String CURRENCY = "JOD";
    public static final String ESTIMATED_REVIEW_TIME = "3-5 Business Days";
}
