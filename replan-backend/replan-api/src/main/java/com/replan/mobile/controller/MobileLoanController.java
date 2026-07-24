package com.replan.mobile.controller;

import com.replan.mobile.auth.MobileAuthContext;
import com.replan.mobile.dto.response.LoanDetailsResponse;
import com.replan.mobile.service.MobileLoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/loans")
@RequiredArgsConstructor
@Tag(name = "Mobile - Loans", description = "Flutter loan details")
public class MobileLoanController {

    private final MobileAuthContext authContext;
    private final MobileLoanService loanService;

    @GetMapping("/details/{id}")
    @Operation(summary = "Get details for one of the authenticated customer's loans")
    public ResponseEntity<LoanDetailsResponse> getLoanDetails(
            @Parameter(description = "Loan id") @PathVariable Long id,
            @RequestHeader(value = "X-Customer-Id", required = false) String customerIdHeader) {
        var customer = authContext.requireCustomer(customerIdHeader);
        return ResponseEntity.ok(loanService.getLoanDetails(customer, id));
    }
}
