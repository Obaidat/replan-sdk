package com.replan.mobile.util;

import com.replan.mobile.exception.MobileValidationException;
import com.replan.cases.enums.RestructuringType;

import java.util.Locale;

public final class RestructuringTypeParser {

    private RestructuringTypeParser() {
    }

    /** "Easy Pay" -> EASY_PAY, "Fast Pay" -> FAST_PAY (case/space insensitive). */
    public static RestructuringType parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new MobileValidationException("restructuringType is required.");
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
        try {
            return RestructuringType.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            throw new MobileValidationException("Unsupported restructuringType: " + raw);
        }
    }
}
