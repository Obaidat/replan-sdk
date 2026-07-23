package com.replan.controller;

import com.replan.dto.request.LoginRequest;
import com.replan.dto.response.AuthLoginResponse;
import com.replan.dto.response.AuthLogoutResponse;
import com.replan.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Employee authentication")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Log in with email and password, returns a JWT")
    public ResponseEntity<AuthLoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Log out the current session")
    public ResponseEntity<AuthLogoutResponse> logout() {
        return ResponseEntity.ok(authService.logout());
    }
}
