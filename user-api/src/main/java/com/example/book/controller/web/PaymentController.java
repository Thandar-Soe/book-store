package com.example.book.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.book.domain.Order;
import com.example.book.service.CartOrderService;

@Controller
@RequestMapping("/payment")
public class PaymentController {

    private final CartOrderService cartOrderService;

    public PaymentController(CartOrderService cartOrderService) {
        this.cartOrderService = cartOrderService;
    }

    @GetMapping("/demo-success")
    public String demoSuccess(@RequestParam Long orderId,
                              RedirectAttributes redirectAttributes) {
        Order order = cartOrderService.verifyAndConfirmPayment(orderId, "demo-" + orderId);
        redirectAttributes.addFlashAttribute("successMessage",
                "Payment successful! Order #" + order.getId() + " is confirmed.");
        return "redirect:/orders";
    }

    @GetMapping("/success")
    public String success(@RequestParam Long orderId,
                          @RequestParam("session_id") String sessionId,
                          RedirectAttributes redirectAttributes) {
        Order order = cartOrderService.verifyAndConfirmPayment(orderId, sessionId);
        redirectAttributes.addFlashAttribute("successMessage",
                "Payment successful! Order #" + order.getId() + " is confirmed.");
        return "redirect:/orders";
    }

    @GetMapping("/cancel")
    public String cancel(@RequestParam Long orderId,
                         RedirectAttributes redirectAttributes) {
        cartOrderService.cancelPayment(orderId);
        redirectAttributes.addFlashAttribute("errorMessage",
                "Payment was cancelled. Order #" + orderId + " was not placed.");
        return "redirect:/cart";
    }
}
