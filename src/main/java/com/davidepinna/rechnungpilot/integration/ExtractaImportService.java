package com.davidepinna.rechnungpilot.integration;

import com.davidepinna.rechnungpilot.common.Address;
import com.davidepinna.rechnungpilot.common.ApiException;
import com.davidepinna.rechnungpilot.company.CompanyRepository;
import com.davidepinna.rechnungpilot.customer.Customer;
import com.davidepinna.rechnungpilot.customer.CustomerRepository;
import com.davidepinna.rechnungpilot.invoice.Invoice;
import com.davidepinna.rechnungpilot.invoice.InvoiceDtos;
import com.davidepinna.rechnungpilot.invoice.InvoiceRepository;
import com.davidepinna.rechnungpilot.invoice.InvoiceService;
import com.davidepinna.rechnungpilot.invoice.VatRate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class ExtractaImportService {
    private final CompanyRepository companyRepository;
    private final CustomerRepository customerRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;

    public ExtractaImportService(CompanyRepository companyRepository,
                                 CustomerRepository customerRepository,
                                 InvoiceRepository invoiceRepository,
                                 InvoiceService invoiceService) {
        this.companyRepository = companyRepository;
        this.customerRepository = customerRepository;
        this.invoiceRepository = invoiceRepository;
        this.invoiceService = invoiceService;
    }

    @Transactional
    public ExtractaImportDtos.Response importInvoice(Long companyId, ExtractaImportDtos.Request request) {
        var existing = invoiceRepository.findByCompanyIdAndExternalSourceAndExternalDocumentId(
                companyId, request.externalSource(), request.externalDocumentId());
        if (existing.isPresent()) return response(existing.get(), true);

        var company = companyRepository.findById(companyId)
                .orElseThrow(() -> ApiException.notFound("COMPANY_NOT_FOUND", "Company not found"));
        Customer customer = customerRepository
                .findFirstByCompanyIdAndNameIgnoreCase(companyId, request.customer().name().trim())
                .orElseGet(() -> customerRepository.save(new Customer(company,
                        request.customer().name().trim(),
                        new Address("Imported from Extracta", "1", "8000", "Zürich", "CH"), null)));

        VatRate vatRate = inferVatRate(request.totals());
        List<InvoiceDtos.LineRequest> lines = request.lines().stream()
                .map(line -> new InvoiceDtos.LineRequest(line.description(),
                        BigDecimal.valueOf(line.quantity()), line.unitPrice(), BigDecimal.ZERO, vatRate))
                .toList();
        LocalDate issueDate = parseDate(request.issueDate());
        var created = invoiceService.create(companyId,
                new InvoiceDtos.InvoiceRequest(customer.getId(), issueDate, request.dueDate(), lines));
        Invoice invoice = invoiceRepository.findByIdAndCompanyId(created.id(), companyId).orElseThrow();
        invoice.markImported(request.externalSource(), request.externalDocumentId());
        invoiceRepository.save(invoice);
        return response(invoice, false);
    }

    private VatRate inferVatRate(ExtractaImportDtos.Totals totals) {
        if (totals.netAmount().signum() == 0 || totals.vatAmount().signum() == 0) return VatRate.ZERO;
        BigDecimal percent = totals.vatAmount().multiply(new BigDecimal("100"))
                .divide(totals.netAmount(), 2, RoundingMode.HALF_UP);
        VatRate best = VatRate.ZERO;
        BigDecimal bestDifference = null;
        for (VatRate rate : VatRate.values()) {
            BigDecimal difference = percent.subtract(rate.percent()).abs();
            if (bestDifference == null || difference.compareTo(bestDifference) < 0) {
                best = rate;
                bestDifference = difference;
            }
        }
        return best;
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) return LocalDate.now();
        try { return LocalDate.parse(value.trim()); }
        catch (RuntimeException ex) {
            throw ApiException.badRequest("INVALID_ISSUE_DATE", "Issue date must use yyyy-MM-dd");
        }
    }

    private ExtractaImportDtos.Response response(Invoice invoice, boolean replayed) {
        return new ExtractaImportDtos.Response(invoice.getId(), invoice.getStatus().name(),
                invoice.getTotalGross(), invoice.getExternalSource(),
                invoice.getExternalDocumentId(), replayed);
    }
}
