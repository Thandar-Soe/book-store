package com.example.book.controller.web;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.book.domain.CartItem;
import com.example.book.domain.Order;
import com.example.book.dto.CheckoutRequest;
import com.example.book.dto.PaymentCheckout;
import com.example.book.service.CartOrderService;
import com.example.book.service.AddressService;
import com.example.book.service.DeliveryLocationService;

import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartOrderService cartOrderService;
    private final AddressService addressService;
    private final DeliveryLocationService deliveryLocationService;

    public CartController(CartOrderService cartOrderService,
                          AddressService addressService,
                          DeliveryLocationService deliveryLocationService) {
        this.cartOrderService = cartOrderService;
        this.addressService = addressService;
        this.deliveryLocationService = deliveryLocationService;
    }

    @GetMapping
    public String viewCart(Model model, Authentication authentication) {
        String username = authentication.getName();
        List<CartItem> items = cartOrderService.getCartItems(username);
        int totalQuantity = items.stream().mapToInt(CartItem::getQuantity).sum();

        model.addAttribute("cartItems", items);
        model.addAttribute("totalQuantity", totalQuantity);
        model.addAttribute("cartTotal", cartOrderService.getCartTotal(username));
        model.addAttribute("username", username);
        model.addAttribute("cities", List.of(
                "Yangon",
                "Mandalay",
                "Naypyitaw",
                "Bago",
                "Mawlamyine",
                "Pathein",
                "Taunggyi",
                "Magway",
                "Pyay",
                "Myitkyina"
        ));
        model.addAttribute("savedAddresses", addressService.getAddresses(username));
        model.addAttribute("deliveryLocations", deliveryLocationService.findActiveLocations());
        CheckoutRequest checkout = new CheckoutRequest();
        addressService.getAddresses(username).stream()
                .filter(com.example.book.domain.Address::isDefaultAddress)
                .findFirst()
                .ifPresent(address -> checkout.setAddressId(address.getId()));
        model.addAttribute("checkout", checkout);
        return "user/cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam Long bookId,
                            @RequestParam(defaultValue = "1") int quantity,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        try {
            cartOrderService.addToCart(authentication.getName(), bookId, quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Book added to cart!");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/books";
    }

    @PostMapping("/update/{id}")
    public String updateQuantity(@PathVariable Long id,
                                 @RequestParam int quantity,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        try {
            cartOrderService.updateCartItemQuantity(authentication.getName(), id, quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Cart updated.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/remove/{id}")
    public String removeItem(@PathVariable Long id,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        try {
            cartOrderService.removeCartItem(authentication.getName(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Item removed from cart.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(@Valid @ModelAttribute("checkout") CheckoutRequest checkout,
                           BindingResult result,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please complete all delivery and bank information fields correctly."
            );
            return "redirect:/cart";
        }

        try {
            Order order = cartOrderService.placeOrder(authentication.getName(), checkout);
            PaymentCheckout payment = cartOrderService.createPaymentCheckout(order.getId());
            return "redirect:" + payment.checkoutUrl();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/cart";
        }
    }
}