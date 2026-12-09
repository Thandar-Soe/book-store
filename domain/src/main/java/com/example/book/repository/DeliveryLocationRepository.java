package com.example.book.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.book.domain.DeliveryLocation;

public interface DeliveryLocationRepository extends JpaRepository<DeliveryLocation, Long> {
    List<DeliveryLocation> findByActiveTrueOrderByRegionAscCityAscTownshipAsc();
    boolean existsByCountryAndRegionAndCityAndPostalCode(
            String country, String region, String city, String postalCode);
    Page<DeliveryLocation> findAll(Pageable pageable);
}
