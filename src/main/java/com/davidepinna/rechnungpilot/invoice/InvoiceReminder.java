package com.davidepinna.rechnungpilot.invoice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "invoice_reminders")
public class InvoiceReminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @Column(nullable = false)
    private int level;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fee;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected InvoiceReminder() {
    }

    public InvoiceReminder(Invoice invoice, int level, BigDecimal fee) {
        this.invoice = invoice;
        this.level = level;
        this.fee = fee;
    }

    public Long getId() { return id; }
    public Invoice getInvoice() { return invoice; }
    public int getLevel() { return level; }
    public BigDecimal getFee() { return fee; }
    public Instant getCreatedAt() { return createdAt; }
}