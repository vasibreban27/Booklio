package com.booklio.booklio.service;

import com.booklio.booklio.domain.EmailConfirmationToken;
import com.booklio.booklio.domain.User;
import com.booklio.booklio.repository.EmailConfirmationTokenRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmailConfirmationService {

    private final EmailConfirmationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final UserService userService;

    @Value("${jwt.email-expiration}")
    private Long emailExpiration;

    public String generateConfirmationToken(User user) {
        String token = RandomStringUtils.randomAlphanumeric(64);

        EmailConfirmationToken confirmationToken = EmailConfirmationToken.builder()
                .token(token)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusSeconds(emailExpiration))
                .user(user)
                .build();

        tokenRepository.save(confirmationToken);
        return token;
    }

    public Optional<EmailConfirmationToken> getToken(String token) {
        return tokenRepository.findByToken(token);
    }

    @Transactional
    public void confirmToken(String token) {
        EmailConfirmationToken confirmationToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token invalid"));

        if (confirmationToken.isConfirmed()) {
            throw new RuntimeException("Email-ul a fost deja confirmat");
        }

        if (confirmationToken.isExpired()) {
            throw new RuntimeException("Token-ul a expirat");
        }

        tokenRepository.updateConfirmedAt(token);

        User user = confirmationToken.getUser();
        user.setEnabled(true);

        emailService.sendWelcomeEmail(user.getEmail(), user.getUsername());
    }

    public boolean isUserConfirmed(UUID userId) {
        Optional<EmailConfirmationToken> token = tokenRepository.findByUserId(userId);
        return token.map(EmailConfirmationToken::isConfirmed).orElse(false);
    }

    @Transactional
    public void resendConfirmationToken(String email, UserService userService) {
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilizatorul nu a fost găsit"));

        tokenRepository.findValidTokenByUser(user.getId())
                .ifPresent(tokenRepository::delete);

        String newToken = generateConfirmationToken(user);

        emailService.sendConfirmationEmail(user.getEmail(), user.getUsername(), newToken);
    }
}