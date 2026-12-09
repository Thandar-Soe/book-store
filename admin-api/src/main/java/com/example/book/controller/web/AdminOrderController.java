package com.example.book.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.book.domain.OrderStatus;
import com.example.book.service.CartOrderService;
import com.example.book.service.OrderStatusService;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final CartOrderService cartOrderService;
    private final OrderStatusService orderStatusService;

    public AdminOrderController(CartOrderService cartOrderService, OrderStatusService orderStatusService) {
        this.cartOrderService = cartOrderService;
        this.orderStatusService = orderStatusService;
    }

    @GetMapping
    public String listOrders(Model model) {
        model.addAttribute("orders", cartOrderService.getAllOrders());
        return "admin/orders";
    }

    @GetMapping("/{id}")
    public String orderDetails(@PathVariable Long id, Model model) {
        model.addAttribute("order", cartOrderService.getOrderById(id));
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/order-details";
    }

    @PostMapping("/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam OrderStatus status,
                                    @RequestParam(required = false, defaultValue = "") String note,
                                    RedirectAttributes redirectAttributes) {
        try {
            orderStatusService.changeStatus(id, status, "ADMIN", note);
            redirectAttributes.addFlashAttribute("successMessage", "Order status updated successfully.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }
}
