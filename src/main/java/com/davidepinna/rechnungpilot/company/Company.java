package com.davidepinna.rechnungpilot.company;

import com.davidepinna.rechnungpilot.common.Address;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 70)
    private String name;

    @Embedded
    private Address address;

    @Column(nullable = false, length = 21)
    private String iban;

    @Column(name = "vat_number", length = 20)
    private String vatNumber;

    @Column(length = 255)
    private String email;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Company() {
    }

    public Company(String name, Address address, String iban,
                   String vatNumber, String email) {
        this.name = name;
        this.address = address;
        this.iban = iban;
        this.vatNumber = vatNumber;
        this.email = email;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Address getAddress() { return address; }
    public String getIban() { return iban; }
    public String getVatNumber() { return vatNumber; }
    public String getEmail() { return email; }
    public Instant getCreatedAt() { return createdAt; }
}