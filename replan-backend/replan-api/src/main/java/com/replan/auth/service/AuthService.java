package com.replan.auth.service;

import com.replan.auth.dto.request.LoginRequest;
import com.replan.auth.dto.response.AuthLoginResponse;
import com.replan.auth.dto.response.AuthLogoutResponse;
import com.replan.employee.dto.response.EmployeeResponse;
import com.replan.employee.Employee;
import com.replan.employee.repository.EmployeeRepository;
import com.replan.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthLoginResponse login(LoginRequest request) {
        Employee employee = employeeRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), employee.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateToken(employee.getEmail(), employee.getId());
        return AuthLoginResponse.builder()
                .token(token)
                .employee(EmployeeResponse.from(employee))
                .build();
    }

    public AuthLogoutResponse logout() {
        return AuthLogoutResponse.builder()
                .message("Logged out successfully")
                .build();
    }
}
