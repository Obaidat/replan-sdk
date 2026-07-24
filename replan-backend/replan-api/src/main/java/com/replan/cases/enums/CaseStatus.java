package com.replan.cases.enums;

import com.replan.cases.service.CaseService;
import com.replan.customer.Customer;

import java.util.List;

public enum CaseStatus {
    // Customer self-service submission (mobile), not yet picked up by a
    // committee member. Counts as an active/open case just like
    // UNDER_REVIEW so it appears in the committee's Cases queue.
    SUBMITTED,
    APPROVED,
    REJECTED,
    UNDER_REVIEW,
    NEED_MORE_INFORMATION,
    // Customer withdrew the request (mobile "Cancel Request"). Terminal,
    // like APPROVED/REJECTED — the underlying loan is left untouched.
    CANCELLED;

    // Cases still open/awaiting a decision — the committee's Cases queue
    // (CaseService.ACTIVE_STATUSES) and mobile's "loan already has an open
    // restructuring request" eligibility check both mean the same thing;
    // defined once here so neither has to duplicate the list.
    public static final List<CaseStatus> ACTIVE =
            List.of(SUBMITTED, UNDER_REVIEW, NEED_MORE_INFORMATION);

    // Per BACKEND_REQUIREMENTS.md Feature 7: only "submitted" or
    // "under_review" requests may be cancelled — NEED_MORE_INFORMATION
    // (additional_information_required) is deliberately excluded there.
    public static final List<CaseStatus> CANCELLABLE =
            List.of(SUBMITTED, UNDER_REVIEW);
}
