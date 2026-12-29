package com.huntingtoncare.auth;

public interface PasswordResetNotifier {
    void send(String email, String resetUrl);
}