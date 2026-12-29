package com.davidepinna.rechnungpilot.customer;

import com.davidepinna.rechnungpilot.common.Address;
import com.davidepinna.rechnungpilot.company.Company;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false, length = 70)
    private String name;

    @Embedded
    private Address address;

    @Column(length = 255)
    private String email;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Customer() {
    }

    public Customer(Company company, String name, Address address, String email) {
        this.company = company;
        this.name = name;
        this.address = address;
        this.email = email;
    }

    public void update(String name, Address address, String email) {
        this.name = name;
        this.address = address;
        this.email = email;
    }

    public Long getId() { return id; }
    public Company getCompany() { return company; }
    public String getName() { return name; }
    public Address getAddress() { return address; }
    public String getEmail() { return email; }
    public Instant getCreatedAt() { return createdAt; }
}