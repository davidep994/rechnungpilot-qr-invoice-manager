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

@Entity
@Table(name = "invoice_lines")
public class InvoiceLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal quantity;

    @Column(name = "unit_price_net", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPriceNet;

    @Column(name = "discount_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercent = BigDecimal.ZERO;

    @Column(name = "vat_rate", nullable = false, precision = 4, scale = 1)
    private BigDecimal vatRate;

    @Column(name = "line_net", nullable = false, precision = 12, scale = 2)
    private BigDecimal lineNet;

    protected InvoiceLine() {
    }

    public InvoiceLine(int position, String description, BigDecimal quantity,
                       BigDecimal unitPriceNet, BigDecimal discountPercent,
                       BigDecimal vatRate, BigDecimal lineNet) {
        this.position = position;
        this.description = description;
        this.quantity = quantity;
        this.unitPriceNet = unitPriceNet;
        this.discountPercent = discountPercent;
        this.vatRate = vatRate;
        this.lineNet = lineNet;
    }

    void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }

    public Long getId() { return id; }
    public Invoice getInvoice() { return invoice; }
    public int getPosition() { return position; }
    public String getDescription() { return description; }
    public BigDecimal getQuantity() { return quantity; }
    public BigDecimal getUnitPriceNet() { return unitPriceNet; }
    public BigDecimal getDiscountPercent() { return discountPercent; }
    public BigDecimal getVatRate() { return vatRate; }
    public BigDecimal getLineNet() { return lineNet; }
}