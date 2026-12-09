package com.example.book.controller.api;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.book.service.DeliveryLocationService;

@RestController
@RequestMapping("/api/locations")
public class DeliveryLocationApiController {

    private final DeliveryLocationService locationService;

    public DeliveryLocationApiController(DeliveryLocationService locationService) {
        this.locationService = locationService;
    }

    @PostMapping("/import")
    public int importLocations(@RequestParam("file") MultipartFile file,
                               Authentication authentication) {
        return locationService.importExcel(file);
    }
}
