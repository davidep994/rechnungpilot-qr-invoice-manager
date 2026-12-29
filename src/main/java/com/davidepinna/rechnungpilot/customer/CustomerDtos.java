package com.davidepinna.rechnungpilot.customer;

import com.davidepinna.rechnungpilot.auth.AuthDtos;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class CustomerDtos {

    private CustomerDtos() {
    }

    public record CustomerRequest(
            @NotBlank @Size(max = 70) String name,
            @Valid AuthDtos.AddressRequest address,
            @Email @Size(max = 255) String email) {
    }

    public record CustomerResponse(
            Long id,
            String name,
            String street,
            String buildingNumber,
            String postalCode,
            String city,
            String country,
            String email) {

        public static CustomerResponse from(Customer customer) {
            return new CustomerResponse(
                    customer.getId(),
                    customer.getName(),
                    customer.getAddress().getStreet(),
                    customer.getAddress().getBuildingNumber(),
                    customer.getAddress().getPostalCode(),
                    customer.getAddress().getCity(),
                    customer.getAddress().getCountry(),
                    customer.getEmail());
        }
    }
}