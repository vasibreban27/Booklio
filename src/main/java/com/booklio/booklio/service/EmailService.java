package com.booklio.booklio.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final EmailTemplateService templateService;

    @Value("${app.email.from:booklio@noreply.com}")
    private String fromEmail;

    @Value("${app.email.confirmation-url:http://localhost:8080/api/auth/confirm}")
    private String confirmationUrl;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Async
    public void sendConfirmationEmail(String toEmail, String username, String confirmationToken) {
        String confirmationLink = confirmationUrl + "?token=" + confirmationToken;

        Map<String, String> variables = templateService.buildConfirmationVariables(
                username, confirmationLink, frontendUrl
        );

        String subject = "Confirmă contul tău Booklio";
        String htmlContent = templateService.loadTemplate("email-confirmation.html", variables);

        sendEmail(toEmail, subject, htmlContent, "confirmare");
    }

    @Async
    public void sendWelcomeEmail(String toEmail, String username) {
        Map<String, String> variables = templateService.buildWelcomeVariables(username, frontendUrl);

        String subject = "Bine ai venit pe Booklio!";
        String htmlContent = templateService.loadTemplate("welcome-email.html", variables);

        sendEmail(toEmail, subject, htmlContent, "bun venit");
    }

    @Async
    public void sendPasswordResetEmail(String toEmail, String username, String resetToken) {
        String resetLink = frontendUrl + "/reset-password?token=" + resetToken;

        Map<String, String> variables = templateService.buildPasswordResetVariables(username, resetLink);

        String subject = "Resetează parola contului Booklio";
        String htmlContent = templateService.loadTemplate("password-reset-email.html", variables);

        sendEmail(toEmail, subject, htmlContent, "resetare parolă");
    }

    private void sendEmail(String toEmail, String subject, String htmlContent, String emailType) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(mimeMessage);

            System.out.println("✓ Email de " + emailType + " trimis către: " + toEmail);

        } catch (MessagingException e) {
            System.err.println("✗ Eroare la trimiterea email-ului de " + emailType + ": " + e.getMessage());
            throw new RuntimeException("Nu s-a putut trimite email-ul de " + emailType);
        }
    }
}