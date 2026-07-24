package com.replan.mobile.util;

import com.replan.cases.enums.CaseStatus;

/** LoanCase (the persisted "case") status <-> the mobile "application status" vocabulary. */
public final class MobileStatusMapper {

    private MobileStatusMapper() {
    }

    public static String applicationStatus(CaseStatus status) {
        return switch (status) {
            case SUBMITTED -> "submitted";
            case UNDER_REVIEW -> "under_review";
            case NEED_MORE_INFORMATION -> "additional_information_required";
            case APPROVED -> "approved";
            case REJECTED -> "rejected";
            case CANCELLED -> "cancelled";
        };
    }
}
