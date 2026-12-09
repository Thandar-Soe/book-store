package com.example.book.dto;

import jakarta.validation.constraints.NotBlank;

public class DeliveryLocationRequest {

    @NotBlank
    private String region;

    @NotBlank
    private String city;

    private String township;

    private String postalCode;

    private String country = "Myanmar";

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getTownship() { return township; }
    public void setTownship(String township) { this.township = township; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
}
