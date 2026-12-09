package com.example.book.controller.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.book.domain.Address;
import com.example.book.service.AddressService;
import com.example.book.service.DeliveryLocationService;

@Controller
@RequestMapping("/addresses")
public class AddressController {

    private final AddressService addressService;
    private final DeliveryLocationService deliveryLocationService;

    public AddressController(AddressService addressService,
                             DeliveryLocationService deliveryLocationService) {
        this.addressService = addressService;
        this.deliveryLocationService = deliveryLocationService;
    }

    @GetMapping
    public String listAddresses(Model model, Authentication authentication) {
        model.addAttribute("addresses", addressService.getAddresses(authentication.getName()));
        model.addAttribute("address", new Address());
        model.addAttribute("deliveryLocations", deliveryLocationService.findActiveLocations());
        return "user/addresses";
    }

    @PostMapping
    public String saveAddress(@ModelAttribute("address") Address address,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        addressService.saveAddress(authentication.getName(), address);
        redirectAttributes.addFlashAttribute("successMessage", "Address saved successfully.");
        return "redirect:/addresses";
    }

    @PostMapping("/{id}/default")
    public String setDefault(@PathVariable Long id,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        addressService.setDefaultAddress(authentication.getName(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Default address updated.");
        return "redirect:/addresses";
    }

    @PostMapping("/{id}/delete")
    public String deleteAddress(@PathVariable Long id,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        addressService.deleteAddress(authentication.getName(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Address deleted.");
        return "redirect:/addresses";
    }
}
