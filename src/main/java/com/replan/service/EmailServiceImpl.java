package com.replan.service;

import com.replan.interfaces.EmailService;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Override
    @Async
    public void sendPasswordResetEmail(
            String to,
            String resetLink
    ) {


        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Reset Your Password");
            message.setText("""
                    Hello,

                    We received a request to reset your password.

                    Click the link below to reset your password:

                    %s

                    This link will expire in 15 minutes.

                    If you did not request a password reset,
                    you can safely ignore this email.

                    Regards,
                    RePlan Team
                    """.formatted(resetLink));

            mailSender.send(message);
            log.info("Password reset email sent successfully to: {}", to);

        } catch (Exception e) {
            // Because this is async, you MUST log errors here, otherwise they disappear.
            log.error("Failed to send password reset email to: {}", to, e);
        }
    }
}
