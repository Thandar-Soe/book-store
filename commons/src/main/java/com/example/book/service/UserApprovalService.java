package com.example.book.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.book.domain.User;
import com.example.book.exception.ResourceNotFoundException;
import com.example.book.repository.UserRepository;

@Service
public class UserApprovalService {

    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final String publicUrl;
    private final String fromAddress;

    public UserApprovalService(UserRepository userRepository,
                               JavaMailSender mailSender,
                               @Value("${app.public-url:http://localhost:8080}") String publicUrl,
                               @Value("${app.mail.from:no-reply@bookstore.local}") String fromAddress) {
        this.userRepository = userRepository;
        this.mailSender = mailSender;
        this.publicUrl = publicUrl.replaceAll("/$", "");
        this.fromAddress = fromAddress;
    }

    @Transactional
    public boolean approve(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        if (user.isEnabled()) {
            return false;
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalStateException("This user does not have an email address.");
        }

        user.setEnabled(true);
        userRepository.save(user);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(user.getEmail());
        message.setSubject("Your Book Store account has been approved");
        message.setText("Hello " + user.getUsername() + ",\n\n"
                + "Your Book Store account has been approved. You can now sign in at:\n"
                + publicUrl + "/login\n");
        mailSender.send(message);

        return true;
    }
}