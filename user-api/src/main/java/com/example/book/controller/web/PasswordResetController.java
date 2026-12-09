package com.example.book.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.book.exception.ResourceNotFoundException;
import com.example.book.service.PasswordResetService;

@Controller
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @GetMapping("/forgot-password")
    public String forgotPassword() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String requestReset(@RequestParam String email,
                               RedirectAttributes redirectAttributes) {
        String resetLink = passwordResetService.createResetRequest(email);

        // Do not reveal whether an account exists for that email.
        redirectAttributes.addFlashAttribute("resetMessage",
                "If that email is registered, password reset instructions have been sent.");

        // Development mode: show the generated link when no mail provider is configured.
        if (resetLink != null) {
            redirectAttributes.addFlashAttribute("developmentResetLink", resetLink);
        }
        return "redirect:/login";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam(required = false) String token, Model model) {
        if (!passwordResetService.isValidToken(token)) {
            model.addAttribute("resetError", "This password reset link is invalid or has expired.");
            return "reset-password";
        }
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token,
                                @RequestParam String password,
                                @RequestParam String confirmPassword,
                                RedirectAttributes redirectAttributes) {
        try {
            passwordResetService.resetPassword(token, password, confirmPassword);
            redirectAttributes.addFlashAttribute("resetMessage",
                    "Password reset successful. Please log in with your new password.");
            return "redirect:/login";
        } catch (IllegalArgumentException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("resetError", ex.getMessage());
            return "redirect:/reset-password?token=" + token;
        }
    }
}
