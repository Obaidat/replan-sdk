package com.replan.interfaces;

public interface EmailService {

    void sendPasswordResetEmail(
            String to,
            String resetLink
    );
}