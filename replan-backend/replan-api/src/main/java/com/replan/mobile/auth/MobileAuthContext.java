package com.replan.mobile.auth;

import com.replan.mobile.exception.MobileUnauthenticatedException;
import com.replan.customer.Customer;
import com.replan.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Auth stub for the mobile (Flutter) API surface: resolves the calling
 * customer from an {@code X-Customer-Id} header instead of a real session,
 * since customer authentication doesn't exist in this backend yet (only
 * Employee/JWT auth does — see AuthController). This is exactly the
 * "requires an authenticated session... exact mechanism not yet defined"
 * gap called out throughout BACKEND_REQUIREMENTS.md.
 *
 * <p>Every mobile controller depends on this class, not the header
 * directly, so swapping in real customer-JWT identity later only touches
 * this file (and SecurityConfig's permitAll for the mobile paths).
 */
@Component
@RequiredArgsConstructor
public class MobileAuthContext {

    private final CustomerRepository customerRepository;

    public Customer requireCustomer(String customerIdHeader) {
        if (customerIdHeader == null || customerIdHeader.isBlank()) {
            throw new MobileUnauthenticatedException(
                    "Missing X-Customer-Id header (auth stub — see MobileAuthContext).");
        }
        long customerId;
        try {
            customerId = Long.parseLong(customerIdHeader.trim());
        } catch (NumberFormatException e) {
            throw new MobileUnauthenticatedException("X-Customer-Id must be numeric.");
        }
        // A bad/unknown id would fail real token validation too, so this is
        // reported as 401 (not 404) to avoid leaking which ids exist.
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new MobileUnauthenticatedException("Unknown customer."));
    }
}
