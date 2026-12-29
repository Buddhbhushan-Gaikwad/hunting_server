package com.huntingtoncare.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.mail", name = "enabled", havingValue = "true")
public class SmtpPasswordResetNotifier implements PasswordResetNotifier {
    private final JavaMailSender mailSender;
    private final String sender;

    public SmtpPasswordResetNotifier(JavaMailSender mailSender,
                                     @Value("${SMTP_FROM:no-reply@huntingtoncare.local}") String sender) {
        this.mailSender = mailSender;
        this.sender = sender;
    }

    @Override
    public void send(String email, String resetUrl) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(email);
        message.setSubject("Huntington Care password reset");
        message.setText("Use this secure link to reset your Huntington Care password. "
                + "It expires in 30 minutes and can only be used once:\n\n" + resetUrl);
        mailSender.send(message);
    }
}