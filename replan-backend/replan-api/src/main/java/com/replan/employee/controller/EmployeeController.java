package com.replan.employee.controller;

import com.replan.employee.dto.request.UpdateProfileRequest;
import com.replan.employee.dto.response.EmployeeResponse;
import com.replan.employee.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Authenticated employee's own profile")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping("/me")
    @Operation(summary = "Get the current employee's profile")
    public ResponseEntity<EmployeeResponse> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(employeeService.getProfile(userDetails.getUsername()));
    }

    @PatchMapping("/me")
    @Operation(summary = "Update the current employee's profile")
    public ResponseEntity<EmployeeResponse> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(employeeService.updateProfile(userDetails.getUsername(), request));
    }
}
