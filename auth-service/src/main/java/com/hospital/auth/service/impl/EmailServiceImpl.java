package com.hospital.auth.service.impl;

import com.hospital.auth.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    @Value("${spring.mail.username:noreply@hospital.com}")
    private String fromAddress;

    @Value("${app.frontend.reset-password-url:http://localhost:3000/reset-password}")
    private String resetPasswordUrl;

    @Override
    @Async("taskExecutor")
    public void sendPasswordResetEmail(String toEmail, String username, String resetToken) {
        try {
            Context context = new Context();
            context.setVariable("username", username);
            context.setVariable("resetLink", resetPasswordUrl + "?token=" + resetToken);

            String html = templateEngine.process("password-reset-email", context);
            sendHtmlEmail(toEmail, "Reset your password", html);
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}", toEmail, e);
        }
    }

    @Override
    @Async("taskExecutor")
    public void sendAccountLockedEmail(String toEmail, String username) {
        try {
            String html = "<p>Hi " + username + ",</p>"
                    + "<p>Your account has been temporarily locked due to multiple failed login attempts. "
                    + "It will automatically unlock after the lockout period, or you can reset your password.</p>";
            sendHtmlEmail(toEmail, "Your account has been locked", html);
        } catch (Exception e) {
            log.error("Failed to send account-locked email to {}", toEmail, e);
        }
    }

    private void sendHtmlEmail(String to, String subject, String html) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(fromAddress);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(html, true);
        mailSender.send(message);
    }
}