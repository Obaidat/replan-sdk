package com.replan.mobile.controller;

import com.replan.mobile.auth.MobileAuthContext;
import com.replan.mobile.dto.response.HomeDashboardResponse;
import com.replan.mobile.service.MobileHomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/home")
@RequiredArgsConstructor
@Tag(name = "Mobile - Home", description = "Flutter Home dashboard")
public class MobileHomeController {

    private final MobileAuthContext authContext;
    private final MobileHomeService homeService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get the customer's Home dashboard (balances, accounts)")
    public ResponseEntity<HomeDashboardResponse> getDashboard(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerIdHeader) {
        var customer = authContext.requireCustomer(customerIdHeader);
        return ResponseEntity.ok(homeService.getDashboard(customer));
    }
}
