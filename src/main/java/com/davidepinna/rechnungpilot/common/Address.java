package com.davidepinna.rechnungpilot.common;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Address {

    @Column(name = "street", nullable = false, length = 70)
    private String street;

    @Column(name = "building_number", nullable = false, length = 16)
    private String buildingNumber;

    @Column(name = "postal_code", nullable = false, length = 16)
    private String postalCode;

    @Column(name = "city", nullable = false, length = 35)
    private String city;

    @Column(name = "country", nullable = false, length = 2)
    private String country;

    protected Address() {
    }

    public Address(String street, String buildingNumber, String postalCode,
                   String city, String country) {
        this.street = street;
        this.buildingNumber = buildingNumber;
        this.postalCode = postalCode;
        this.city = city;
        this.country = country;
    }

    public String getStreet() { return street; }
    public String getBuildingNumber() { return buildingNumber; }
    public String getPostalCode() { return postalCode; }
    public String getCity() { return city; }
    public String getCountry() { return country; }
}