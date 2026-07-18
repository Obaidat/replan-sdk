package com.replan.controller;

import com.replan.dto.request.UpdateProfileRequest;
import com.replan.dto.response.EmployeeResponse;
import com.replan.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping("/me")
    public ResponseEntity<EmployeeResponse> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(employeeService.getProfile(userDetails.getUsername()));
    }

    @PatchMapping("/me")
    public ResponseEntity<EmployeeResponse> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(employeeService.updateProfile(userDetails.getUsername(), request));
    }
}
