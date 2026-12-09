package com.example.book_store;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import com.example.book.domain.Role;
import com.example.book.domain.User;
import com.example.book.repository.UserRepository;
import com.example.book.service.UserApprovalService;

@ExtendWith(MockitoExtension.class)
class UserApprovalServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JavaMailSender mailSender;

    @Test
    void approvingPendingUserEnablesAccountAndSendsLoginEmail() {
        User user = new User("reader", "encoded-password", Role.USER);
        user.setEmail("reader@example.com");
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        UserApprovalService userApprovalService = new UserApprovalService(userRepository, mailSender,
                "http://localhost:8080/", "no-reply@bookstore.local");

        assertTrue(userApprovalService.approve(7L));

        assertTrue(user.isEnabled());
        verify(userRepository).save(user);
        ArgumentCaptor<SimpleMailMessage> message = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(message.capture());
        assertTrue(message.getValue().getText().contains("http://localhost:8080/login"));
        assertTrue(message.getValue().getSubject().contains("approved"));
        org.junit.jupiter.api.Assertions.assertArrayEquals(
                new String[] {"reader@example.com"}, message.getValue().getTo());
    }

    @Test
    void alreadyApprovedUserDoesNotReceiveDuplicateEmail() {
        User user = new User("reader", "encoded-password", Role.USER);
        user.setEmail("reader@example.com");
        user.setEnabled(true);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        UserApprovalService userApprovalService = new UserApprovalService(userRepository, mailSender,
            "http://localhost:8080", "no-reply@bookstore.local");

        assertFalse(userApprovalService.approve(7L));

        verify(userRepository, never()).save(any(User.class));
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }
}