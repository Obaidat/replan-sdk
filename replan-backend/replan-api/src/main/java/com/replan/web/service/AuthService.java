package com.replan.web.service;

import com.replan.web.dto.request.LoginRequest;
import com.replan.web.dto.response.AuthLoginResponse;
import com.replan.web.dto.response.AuthLogoutResponse;
import com.replan.web.dto.response.EmployeeResponse;
import com.replan.web.model.Employee;
import com.replan.web.repository.EmployeeRepository;
import com.replan.web.security.JwtService;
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
