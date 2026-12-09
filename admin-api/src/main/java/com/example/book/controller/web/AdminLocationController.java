package com.example.book.controller.web;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.book.service.DeliveryLocationService;

@Controller
@RequestMapping("/admin/locations")
public class AdminLocationController {

    private final DeliveryLocationService locationService;

    public AdminLocationController(DeliveryLocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public String locations(Model model,
                            @RequestParam(required = false, defaultValue = "0") int page,
                            @RequestParam(required = false, defaultValue = "10") int size,
                            @RequestParam(required = false, defaultValue = "region") String sortBy,
                            @RequestParam(required = false, defaultValue = "asc") String sortDir) {
        if (page < 0) page = 0;
        if (size < 1) size = 10;

        if (!java.util.Set.of("region", "city", "township", "postalCode", "country", "id")
                .contains(sortBy)) {
            sortBy = "region";
        }

        Sort sort = "desc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<com.example.book.domain.DeliveryLocation> locationPage =
                locationService.findAllLocations(pageable);

        model.addAttribute("locationPage", locationPage);
        model.addAttribute("locations", locationPage.getContent());
        model.addAttribute("size", size);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);

        int totalPages = locationPage.getTotalPages();
        int currentPage = locationPage.getNumber();
        int startPage = Math.max(0, currentPage - 2);
        int endPage = Math.min(Math.max(totalPages - 1, 0), currentPage + 2);

        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);

        return "admin/locations";
    }

    @PostMapping("/import")
    public String importLocations(@RequestParam("file") MultipartFile file,
                                  RedirectAttributes redirectAttributes) {
        try {
            int imported = locationService.importExcel(file);
            redirectAttributes.addFlashAttribute("successMessage",
                    imported + " delivery locations imported successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/locations";
    }
}
