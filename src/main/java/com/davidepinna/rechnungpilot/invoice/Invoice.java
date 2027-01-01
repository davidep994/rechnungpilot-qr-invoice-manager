package com.davidepinna.rechnungpilot.invoice;

import com.davidepinna.rechnungpilot.company.Company;
import com.davidepinna.rechnungpilot.customer.Customer;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(length = 20)
    private String number;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InvoiceStatus status = InvoiceStatus.DRAFT;

    @Column(nullable = false, length = 3)
    private String currency = "CHF";

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "subtotal_net", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotalNet = BigDecimal.ZERO;

    @Column(name = "vat_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal vatTotal = BigDecimal.ZERO;

    @Column(name = "total_gross", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalGross = BigDecimal.ZERO;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<InvoiceLine> lines = new ArrayList<>();

    @Column(name = "external_source", length = 40)
    private String externalSource;

    @Column(name = "external_document_id", length = 80)
    private String externalDocumentId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected Invoice() {
    }

    public Invoice(Company company, Customer customer,
                   LocalDate issueDate, LocalDate dueDate) {
        this.company = company;
        this.customer = customer;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
    }

    public void markImported(String externalSource, String externalDocumentId) {
        this.externalSource = externalSource;
        this.externalDocumentId = externalDocumentId;
        this.updatedAt = Instant.now();
    }

    public void updateDraft(Customer customer, LocalDate issueDate,
                            LocalDate dueDate) {
        this.customer = customer;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.updatedAt = Instant.now();
    }

    public void replaceLines(List<InvoiceLine> newLines) {
        lines.clear();
        newLines.forEach(this::addLine);
    }

    public void addLine(InvoiceLine line) {
        line.setInvoice(this);
        lines.add(line);
    }

    public void applyTotals(BigDecimal subtotalNet, BigDecimal vatTotal,
                            BigDecimal totalGross) {
        this.subtotalNet = subtotalNet;
        this.vatTotal = vatTotal;
        this.totalGross = totalGross;
        this.updatedAt = Instant.now();
    }

    public void markSent(String number) {
        this.number = number;
        this.status = InvoiceStatus.SENT;
        this.updatedAt = Instant.now();
    }

    public void markPaid() {
        this.status = InvoiceStatus.PAID;
        this.updatedAt = Instant.now();
    }

    public void markOverdue() {
        this.status = InvoiceStatus.OVERDUE;
        this.updatedAt = Instant.now();
    }

    public void markCancelled() {
        this.status = InvoiceStatus.CANCELLED;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Company getCompany() { return company; }
    public Customer getCustomer() { return customer; }
    public String getNumber() { return number; }
    public InvoiceStatus getStatus() { return status; }
    public String getCurrency() { return currency; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public BigDecimal getSubtotalNet() { return subtotalNet; }
    public BigDecimal getVatTotal() { return vatTotal; }
    public BigDecimal getTotalGross() { return totalGross; }
    public List<InvoiceLine> getLines() { return lines; }
    public String getExternalSource() { return externalSource; }
    public String getExternalDocumentId() { return externalDocumentId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}