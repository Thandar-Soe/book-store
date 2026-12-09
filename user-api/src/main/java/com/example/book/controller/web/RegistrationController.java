package com.example.book.controller.web;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.book.domain.Role;
import com.example.book.domain.User;
import com.example.book.dto.RegisterRequest;
import com.example.book.repository.UserRepository;

import jakarta.validation.Valid;

@Controller
public class RegistrationController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "register";
    }

    @PostMapping("/register")
    public String processRegistration(
            @Valid @ModelAttribute("registerRequest") RegisterRequest req,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (userRepository.existsByUsername(req.getUsername())) {
            bindingResult.rejectValue("username", "duplicate", "Username is already taken");
        }

        if (req.getPassword() != null && !req.getPassword().equals(req.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }

        if (req.getEmail() != null && userRepository.existsByEmailIgnoreCase(req.getEmail().trim())) {
            bindingResult.rejectValue("email", "duplicate", "Email is already registered");
        }

        if (bindingResult.hasErrors()) {
            return "register";
        }

        User newUser = new User();
        newUser.setUsername(req.getUsername().trim());
        newUser.setPassword(passwordEncoder.encode(req.getPassword()));
        newUser.setRole(Role.USER);
        newUser.setEnabled(false); // Requires admin approval before login
        newUser.setEmail(req.getEmail());

        userRepository.save(newUser);

        redirectAttributes.addFlashAttribute(
                "registeredMessage",
                "Registration submitted! Please wait for an admin to approve your account before logging in."
        );
        return "redirect:/login";
    }
}
