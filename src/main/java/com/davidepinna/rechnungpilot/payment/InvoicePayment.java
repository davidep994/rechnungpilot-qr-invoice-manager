package com.davidepinna.rechnungpilot.payment;

import com.davidepinna.rechnungpilot.company.Company;
import com.davidepinna.rechnungpilot.invoice.Invoice;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "invoice_payments")
public class InvoicePayment {

    public enum Source {
        MANUAL, CAMT054
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency = "CHF";

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Source source;

    @Column(length = 35)
    private String reference;

    @Column(name = "bank_reference", length = 100)
    private String bankReference;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected InvoicePayment() {
    }

    public InvoicePayment(Company company, Invoice invoice, BigDecimal amount,
                          String currency, LocalDate paymentDate, Source source,
                          String reference, String bankReference) {
        this.company = company;
        this.invoice = invoice;
        this.amount = amount;
        this.currency = currency;
        this.paymentDate = paymentDate;
        this.source = source;
        this.reference = reference;
        this.bankReference = bankReference;
    }

    public Long getId() { return id; }
    public Company getCompany() { return company; }
    public Invoice getInvoice() { return invoice; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public Source getSource() { return source; }
    public String getReference() { return reference; }
    public String getBankReference() { return bankReference; }
    public Instant getCreatedAt() { return createdAt; }
}