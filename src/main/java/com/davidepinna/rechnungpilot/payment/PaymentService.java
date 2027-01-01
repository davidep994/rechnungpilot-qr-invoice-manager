package com.davidepinna.rechnungpilot.payment;

import com.davidepinna.rechnungpilot.common.ApiException;
import com.davidepinna.rechnungpilot.company.Company;
import com.davidepinna.rechnungpilot.company.CompanyRepository;
import com.davidepinna.rechnungpilot.invoice.Invoice;
import com.davidepinna.rechnungpilot.invoice.InvoiceRepository;
import com.davidepinna.rechnungpilot.invoice.InvoiceStatus;
import com.davidepinna.rechnungpilot.invoice.QrBillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class PaymentService {

    private final InvoiceRepository invoiceRepository;
    private final InvoicePaymentRepository paymentRepository;
    private final CompanyRepository companyRepository;
    private final QrBillService qrBillService;

    public PaymentService(InvoiceRepository invoiceRepository,
                          InvoicePaymentRepository paymentRepository,
                          CompanyRepository companyRepository,
                          QrBillService qrBillService) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.companyRepository = companyRepository;
        this.qrBillService = qrBillService;
    }

    public record PaymentResponse(Long id, Long invoiceId, BigDecimal amount,
                                  String currency, LocalDate paymentDate,
                                  String source, String reference) {
        public static PaymentResponse from(InvoicePayment payment) {
            return new PaymentResponse(
                    payment.getId(),
                    payment.getInvoice() == null
                            ? null : payment.getInvoice().getId(),
                    payment.getAmount(),
                    payment.getCurrency(),
                    payment.getPaymentDate(),
                    payment.getSource().name(),
                    payment.getReference());
        }
    }

    public record BalanceResponse(Long invoiceId, BigDecimal totalGross,
                                  BigDecimal paidAmount,
                                  BigDecimal remainingAmount, String status) {
    }

    public record ImportResponse(int entries, int matched, int unmatched,
                                 int duplicates) {
    }

    @Transactional
    public BalanceResponse addManualPayment(Long companyId, Long invoiceId,
                                            BigDecimal amount,
                                            LocalDate paymentDate) {
        Invoice invoice = ownedInvoice(companyId, invoiceId);
        if (invoice.getStatus() != InvoiceStatus.SENT
                && invoice.getStatus() != InvoiceStatus.OVERDUE) {
            throw ApiException.conflict("INVOICE_NOT_PAYABLE",
                    "Payments can only be added to sent or overdue invoices");
        }
        if (amount == null || amount.signum() <= 0) {
            throw ApiException.badRequest("INVALID_AMOUNT",
                    "Amount must be positive");
        }
        paymentRepository.save(new InvoicePayment(
                invoice.getCompany(), invoice, amount, invoice.getCurrency(),
                paymentDate == null ? LocalDate.now() : paymentDate,
                InvoicePayment.Source.MANUAL, null, null));
        updatePaidStatus(invoice);
        return balance(companyId, invoiceId);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> payments(Long companyId, Long invoiceId) {
        ownedInvoice(companyId, invoiceId);
        return paymentRepository
                .findByInvoiceIdOrderByPaymentDateAscIdAsc(invoiceId)
                .stream().map(PaymentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BalanceResponse balance(Long companyId, Long invoiceId) {
        Invoice invoice = ownedInvoice(companyId, invoiceId);
        BigDecimal paid = paymentRepository.sumByInvoiceId(invoiceId);
        BigDecimal remaining = invoice.getTotalGross().subtract(paid);
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            paid = invoice.getTotalGross();
            remaining = BigDecimal.ZERO;
        }
        if (remaining.signum() < 0) {
            remaining = BigDecimal.ZERO;
        }
        return new BalanceResponse(invoiceId, invoice.getTotalGross(), paid,
                remaining, invoice.getStatus().name());
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> unmatched(Long companyId) {
        return paymentRepository
                .findByCompanyIdAndInvoiceIsNullOrderByPaymentDateAsc(companyId)
                .stream().map(PaymentResponse::from).toList();
    }

    @Transactional
    public ImportResponse importCamt054(Long companyId, byte[] xml) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> ApiException.notFound(
                        "COMPANY_NOT_FOUND", "Company not found"));
        List<Camt054Parser.Entry> entries;
        try {
            entries = Camt054Parser.parse(xml);
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest("INVALID_CAMT054",
                    "The uploaded file is not a valid camt.054");
        }
        int matched = 0;
        int unmatched = 0;
        int duplicates = 0;
        for (Camt054Parser.Entry entry : entries) {
            if (entry.bankReference() != null
                    && paymentRepository.existsByCompanyIdAndBankReference(
                    companyId, entry.bankReference())) {
                duplicates++;
                continue;
            }
            Invoice invoice = findByReference(companyId, entry.reference());
            paymentRepository.save(new InvoicePayment(
                    company, invoice, entry.amount(), entry.currency(),
                    entry.bookingDate(), InvoicePayment.Source.CAMT054,
                    entry.reference(), entry.bankReference()));
            if (invoice == null) {
                unmatched++;
            } else {
                matched++;
                updatePaidStatus(invoice);
            }
        }
        return new ImportResponse(entries.size(), matched, unmatched, duplicates);
    }

    private Invoice findByReference(Long companyId, String reference) {
        if (reference == null || reference.isBlank()) {
            return null;
        }
        String normalized = reference.replaceAll("\\s", "");
        return invoiceRepository
                .findByCompanyIdOrderByIssueDateDescIdDesc(companyId).stream()
                .filter(invoice -> invoice.getStatus() == InvoiceStatus.SENT
                        || invoice.getStatus() == InvoiceStatus.OVERDUE)
                .filter(invoice -> normalized.equals(
                        qrBillService.qrBill(companyId, invoice.getId())
                                .reference()))
                .findFirst()
                .orElse(null);
    }

    private void updatePaidStatus(Invoice invoice) {
        BigDecimal paid = paymentRepository.sumByInvoiceId(invoice.getId());
        if (paid.compareTo(invoice.getTotalGross()) >= 0) {
            invoice.markPaid();
        }
    }

    private Invoice ownedInvoice(Long companyId, Long invoiceId) {
        return invoiceRepository.findByIdAndCompanyId(invoiceId, companyId)
                .orElseThrow(() -> ApiException.notFound(
                        "INVOICE_NOT_FOUND", "Invoice not found"));
    }
}
