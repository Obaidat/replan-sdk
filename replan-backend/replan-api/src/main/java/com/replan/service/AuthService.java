package com.replan.service;

import com.replan.dto.request.LoginRequest;
import com.replan.dto.response.AuthLoginResponse;
import com.replan.dto.response.AuthLogoutResponse;
import com.replan.dto.response.EmployeeResponse;
import com.replan.model.Employee;
import com.replan.repository.EmployeeRepository;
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
