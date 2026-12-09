package com.example.book.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.book.domain.PasswordResetToken;
import com.example.book.domain.User;
import com.example.book.exception.ResourceNotFoundException;
import com.example.book.repository.PasswordResetTokenRepository;
import com.example.book.repository.UserRepository;

@Service
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final String publicUrl;

    public PasswordResetService(UserRepository userRepository,
                                PasswordResetTokenRepository tokenRepository,
                                PasswordEncoder passwordEncoder,
                                @Value("${app.public-url:http://localhost:8080}") String publicUrl) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.publicUrl = publicUrl.replaceAll("/$", "");
    }

    @Transactional
    public String createResetRequest(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }

        return userRepository.findByEmailIgnoreCase(email.trim())
                .map(user -> {
                    tokenRepository.deleteByUser(user);

                    byte[] random = new byte[32];
                    new SecureRandom().nextBytes(random);
                    String token = HexFormat.of().formatHex(random);
                    PasswordResetToken resetToken = new PasswordResetToken(
                            token,
                            user,
                            LocalDateTime.now().plusMinutes(30)
                    );
                    tokenRepository.save(resetToken);
                    return publicUrl + "/reset-password?token=" + token;
                })
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public boolean isValidToken(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        return tokenRepository.findByToken(token)
                .map(reset -> !reset.isUsed() && !reset.isExpired())
                .orElse(false);
    }

    @Transactional
    public void resetPassword(String token, String newPassword, String confirmPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        PasswordResetToken reset = tokenRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Password reset token is invalid or has expired."));

        if (reset.isUsed()) {
            throw new ResourceNotFoundException("Password reset token is invalid or has been used.");
        }
        if (reset.isExpired()) {
            throw new ResourceNotFoundException("Password reset token has expired.");
        }

        User user = reset.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        reset.setUsed(true);
        tokenRepository.save(reset);
    }
}
