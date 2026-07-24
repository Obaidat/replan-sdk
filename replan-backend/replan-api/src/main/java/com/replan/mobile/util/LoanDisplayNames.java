package com.replan.mobile.util;

import com.replan.loan.Loan;

/**
 * This backend has no loan nickname/product-name field (see LoanType) — a
 * display name is derived from the loan type instead. Shared by
 * MobileLoanService (Loan Details) and MobileRestructuringService (Track
 * Your Request) so both surfaces render the same name for the same loan.
 */
public final class LoanDisplayNames {

    private LoanDisplayNames() {
    }

    public static String of(Loan loan) {
        return switch (loan.getLoanType()) {
            case PERSONAL -> "Personal Loan";
            case BUSINESS -> "Business Loan";
            case EDUCATION -> "Education Loan";
            case OTHER -> "Loan";
        };
    }
}
