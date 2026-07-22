package com.replan.service;

import com.replan.exception.ResourceNotFoundException;
import com.replan.interfaces.EmailService;
import com.replan.model.Customer;
import com.replan.model.Employee;
import com.replan.model.PasswordResetToken;
import com.replan.repository.CustomerRepository;
import com.replan.repository.EmployeeRepository;
import com.replan.repository.PasswordResetTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmployeeRepository employeeRepository;
    private final EmailService emailService;

    private final PasswordEncoder passwordEncoder;

    private String generateToken() {

        byte[] randomBytes = new byte[32];

        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Transactional
    public void requestPasswordReset(String email) {

        Optional<Employee> employeeOptional =
                employeeRepository.findByEmail(email);

        if (employeeOptional.isEmpty()) {
            throw new ResourceNotFoundException("employee with email: " + email + " is not found");
        }

        Employee employee = employeeOptional.get();

        String rawToken = generateToken();
        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .employee(employee)
                .tokenHash(tokenHash)
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plus(15, ChronoUnit.MINUTES))
        .build();

        passwordResetTokenRepository.save(resetToken);

        emailService.sendPasswordResetEmail(
                employee.getEmail(),
                rawToken
        );
    }

    @Transactional
    public void resetPassword(
            String rawToken,
            String newPassword
    ) {

        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken =
                passwordResetTokenRepository
                        .findByTokenHash(tokenHash)
                        .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (resetToken.isUsed()) {
            throw new BadCredentialsException("Invalid credentials");
        }

        if (resetToken.isExpired()) {
            throw new BadCredentialsException("Invalid credentials");
        }

        Employee employee = resetToken.getEmployee();

        String encodedPassword =
                passwordEncoder.encode(newPassword);

        employee.setPassword(encodedPassword);

        employeeRepository.save(employee);

        resetToken.setUsed(true);

        passwordResetTokenRepository.save(resetToken);
    }

}
