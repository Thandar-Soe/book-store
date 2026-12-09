package com.example.book.controller.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.book.service.CartOrderService;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final CartOrderService cartOrderService;

    public OrderController(CartOrderService cartOrderService) {
        this.cartOrderService = cartOrderService;
    }

    @GetMapping
    public String listOrders(Model model, Authentication authentication) {
        String username = authentication.getName();
        model.addAttribute("orders", cartOrderService.getUserOrders(username));
        model.addAttribute("username", username);
        return "user/orders";
    }
}