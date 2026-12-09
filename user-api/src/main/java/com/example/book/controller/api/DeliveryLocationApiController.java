package com.example.book.controller.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.book.domain.DeliveryLocation;
import com.example.book.service.DeliveryLocationService;

@RestController
@RequestMapping("/api/locations")
public class DeliveryLocationApiController {

    private final DeliveryLocationService locationService;

    public DeliveryLocationApiController(DeliveryLocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public List<DeliveryLocation> getLocations() {
        return locationService.findActiveLocations();
    }
}