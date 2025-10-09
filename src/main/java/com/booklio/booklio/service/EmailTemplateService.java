package com.booklio.booklio.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class EmailTemplateService {

    public String loadTemplate(String templateName, Map<String, String> variables) {
        try {
            String templateContent = loadTemplateFromFile(templateName);
            return replaceVariables(templateContent, variables);
        } catch (IOException e) {
            log.error("Eroare la încărcarea template-ului: {}", templateName, e);
            return createFallbackTemplate(variables);
        }
    }

    private String loadTemplateFromFile(String templateName) throws IOException {
        ClassPathResource resource = new ClassPathResource("templates/" + templateName);
        if (!resource.exists()) {
            throw new IOException("Template file not found: " + templateName);
        }

        try (var inputStream = resource.getInputStream()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private String replaceVariables(String template, Map<String, String> variables) {
        String result = template;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            result = result.replace(placeholder, entry.getValue());
        }
        return result;
    }

    private String createFallbackTemplate(Map<String, String> variables) {
        String username = variables.getOrDefault("username", "Utilizator");
        String confirmationLink = variables.getOrDefault("confirmationLink", "");
        String frontendUrl = variables.getOrDefault("frontendUrl", "http://localhost:3000");

        return """
            <html>
            <body>
                <h2>Booklio - Confirmare Cont</h2>
                <p>Salut %s,</p>
                <p>Te-ai înregistrat pe Booklio. Pentru a-ți activa contul, accesează linkul:</p>
                <p><a href="%s">%s</a></p>
                <p>Echipa Booklio</p>
            </body>
            </html>
            """.formatted(username, confirmationLink, confirmationLink);
    }

    public Map<String, String> buildConfirmationVariables(String username, String confirmationLink, String frontendUrl) {
        Map<String, String> variables = new HashMap<>();
        variables.put("username", username);
        variables.put("confirmationLink", confirmationLink);
        variables.put("frontendUrl", frontendUrl);
        return variables;
    }

    public Map<String, String> buildWelcomeVariables(String username, String frontendUrl) {
        Map<String, String> variables = new HashMap<>();
        variables.put("username", username);
        variables.put("frontendUrl", frontendUrl);
        return variables;
    }

    public Map<String, String> buildPasswordResetVariables(String username, String resetLink) {
        Map<String, String> variables = new HashMap<>();
        variables.put("username", username);
        variables.put("resetLink", resetLink);
        return variables;
    }
}