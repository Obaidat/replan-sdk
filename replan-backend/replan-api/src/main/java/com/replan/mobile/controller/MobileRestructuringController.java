package com.replan.mobile.controller;

import com.replan.mobile.auth.MobileAuthContext;
import com.replan.mobile.dto.request.AdditionalInformationRequest;
import com.replan.mobile.dto.request.CancelRestructureRequest;
import com.replan.mobile.dto.request.RequestRestructureRequest;
import com.replan.mobile.dto.response.*;
import com.replan.mobile.service.MobileRestructuringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoint paths/names match BACKEND_REQUIREMENTS.md verbatim (not
 * REST-nested under /cases) since that's the contract the Flutter app was
 * already built against (Features 4/6/7/8/9); the underlying model is
 * still the exact same LoanCase the committee side uses — see
 * MobileRestructuringService.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Mobile - Restructuring Requests", description = "Flutter loan restructuring request lifecycle")
public class MobileRestructuringController {

    private final MobileAuthContext authContext;
    private final MobileRestructuringService restructuringService;

    @PostMapping("/requestRestructure")
    @Operation(summary = "Submit a new loan restructuring request")
    public ResponseEntity<RequestRestructureResponse> requestRestructure(
            @Valid @RequestBody RequestRestructureRequest request,
            @RequestHeader(value = "X-Customer-Id", required = false) String customerIdHeader) throws Exception {
        var customer = authContext.requireCustomer(customerIdHeader);
        return ResponseEntity.ok(restructuringService.submitRequest(customer, request));
    }

    @GetMapping("/trackRestructureRequest")
    @Operation(summary = "Track the status of a restructuring request")
    public ResponseEntity<TrackRequestResponse> trackRestructureRequest(
            @RequestParam String requestId,
            @RequestHeader(value = "X-Customer-Id", required = false) String customerIdHeader) {
        var customer = authContext.requireCustomer(customerIdHeader);
        return ResponseEntity.ok(restructuringService.trackRequest(customer, requestId));
    }

    @PostMapping("/cancelRestructure")
    @Operation(summary = "Cancel a restructuring request; the underlying loan is left unchanged")
    public ResponseEntity<CancelRestructureResponse> cancelRestructure(
            @Valid @RequestBody CancelRestructureRequest request,
            @RequestHeader(value = "X-Customer-Id", required = false) String customerIdHeader) {
        var customer = authContext.requireCustomer(customerIdHeader);
        return ResponseEntity.ok(restructuringService.cancelRequest(customer, request.getRequestId()));
    }

    @PostMapping("/additionalInformation")
    @Operation(summary = "Answer a specialist's request for additional information")
    public ResponseEntity<AdditionalInformationResponse> additionalInformation(
            @Valid @RequestBody AdditionalInformationRequest request,
            @RequestHeader(value = "X-Customer-Id", required = false) String customerIdHeader) {
        var customer = authContext.requireCustomer(customerIdHeader);
        return ResponseEntity.ok(
                restructuringService.submitAdditionalInformation(customer, request.getRequestId()));
    }

    @GetMapping("/restructureRequests/{requestId}/result")
    @Operation(summary = "Get the final approved/rejected decision for a restructuring request")
    public ResponseEntity<RestructureResultResponse> getResult(
            @PathVariable String requestId,
            @RequestHeader(value = "X-Customer-Id", required = false) String customerIdHeader) {
        var customer = authContext.requireCustomer(customerIdHeader);
        return ResponseEntity.ok(restructuringService.getResult(customer, requestId));
    }
}
