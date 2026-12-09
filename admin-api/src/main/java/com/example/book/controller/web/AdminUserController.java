package com.example.book.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.mail.MailException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.book.domain.Role;
import com.example.book.domain.User;
import com.example.book.repository.UserRepository;
import com.example.book.service.UserApprovalService;

@Controller
@RequestMapping("/admin/users")	
public class AdminUserController {

    private final UserRepository userRepository;
    private final UserApprovalService userApprovalService;

    public AdminUserController(UserRepository userRepository, UserApprovalService userApprovalService) {
        this.userRepository = userRepository;
        this.userApprovalService = userApprovalService;
    }

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", userRepository.findByRoleOrderByIdDesc(Role.USER));
        return "admin/users";
    }

    @PostMapping("/{id}/approve")
    public String approveUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            boolean approved = userApprovalService.approve(id);
            redirectAttributes.addFlashAttribute("successMessage", approved
                    ? "User approved and notification email sent."
                    : "This user is already approved.");
        } catch (MailException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "User approval failed. Check the email address and MailHog configuration, then retry.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }
}