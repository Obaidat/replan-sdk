package com.replan.common;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Shared human-readable reference number generation, used for both
 * committee-created cases ("APP-...") and customer self-service
 * restructuring requests ("LR-...").
 *
 * <p>{@code applicationNumber} is NOT NULL + UNIQUE at the DB level and the
 * id-based {prefix}-{year}-{id} format needs the row's generated id, which
 * (IDENTITY strategy) only exists after the first INSERT. Callers therefore
 * persist with {@link #temporary()} first, then overwrite with
 * {@link #forId} once the id is known — two statements in the same
 * transaction, not a real round trip.
 */
@Component
public class ReferenceNumberGenerator {

    public String temporary() {
        return "TMP-" + UUID.randomUUID();
    }

    public String forId(String prefix, Long id) {
        return "%s-%d-%06d".formatted(prefix, LocalDate.now().getYear(), id);
    }
}
