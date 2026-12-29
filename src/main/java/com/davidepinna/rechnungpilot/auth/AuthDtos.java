package com.davidepinna.rechnungpilot.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record AddressRequest(
            @NotBlank @Size(max = 70) String street,
            @NotBlank @Size(max = 16) String buildingNumber,
            @NotBlank @Size(max = 16) String postalCode,
            @NotBlank @Size(max = 35) String city,
            @NotBlank @Pattern(regexp = "CH|LI", message = "must be CH or LI") String country) {
    }

    public record RegisterRequest(
            @NotBlank @Size(max = 70) String companyName,
            @Valid AddressRequest address,
            @NotBlank String iban,
            @Size(max = 20) String vatNumber,
            @Email @NotBlank String email,
            @NotBlank @Size(min = 8, max = 72) String password) {
    }

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password) {
    }

    public record AuthResponse(
            String token,
            Long userId,
            Long companyId,
            String companyName,
            String email,
            String role,
            boolean qrIban) {
    }
}