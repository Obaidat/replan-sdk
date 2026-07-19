package com.replan.controller;

import com.replan.dto.request.LoginRequest;
import com.replan.dto.response.AuthLoginResponse;
import com.replan.dto.response.AuthLogoutResponse;
import com.replan.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthLoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<AuthLogoutResponse> logout() {
        return ResponseEntity.ok(authService.logout());
    }
}
