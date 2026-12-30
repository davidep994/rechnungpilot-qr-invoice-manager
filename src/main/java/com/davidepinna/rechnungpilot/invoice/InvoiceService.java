package com.davidepinna.rechnungpilot.invoice;

import com.davidepinna.rechnungpilot.common.ApiException;
import com.davidepinna.rechnungpilot.company.Company;
import com.davidepinna.rechnungpilot.company.CompanyRepository;
import com.davidepinna.rechnungpilot.customer.Customer;
import com.davidepinna.rechnungpilot.customer.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final CompanyRepository companyRepository;
    private final CustomerRepository customerRepository;

    public InvoiceService(InvoiceRepository invoiceRepository,
                          CompanyRepository companyRepository,
                          CustomerRepository customerRepository) {
        this.invoiceRepository = invoiceRepository;
        this.companyRepository = companyRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public List<InvoiceDtos.InvoiceResponse> list(Long companyId) {
        return invoiceRepository
                .findByCompanyIdOrderByIssueDateDescIdDesc(companyId).stream()
                .map(InvoiceDtos.InvoiceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public InvoiceDtos.InvoiceResponse get(Long companyId, Long invoiceId) {
        return InvoiceDtos.InvoiceResponse.from(findOwned(companyId, invoiceId));
    }

    @Transactional
    public InvoiceDtos.InvoiceResponse create(Long companyId,
                                              InvoiceDtos.InvoiceRequest request) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> ApiException.notFound(
                        "COMPANY_NOT_FOUND", "Company not found"));
        Customer customer = findCustomer(companyId, request.customerId());

        LocalDate issueDate = request.issueDate() == null
                ? LocalDate.now() : request.issueDate();
        LocalDate dueDate = request.dueDate() == null
                ? issueDate.plusDays(30) : request.dueDate();
        requireValidDates(issueDate, dueDate);

        Invoice invoice = new Invoice(company, customer, issueDate, dueDate);
        applyLines(invoice, request.lines());
        return InvoiceDtos.InvoiceResponse.from(invoiceRepository.save(invoice));
    }

    @Transactional
    public InvoiceDtos.InvoiceResponse update(Long companyId, Long invoiceId,
                                              InvoiceDtos.InvoiceRequest request) {
        Invoice invoice = findOwned(companyId, invoiceId);
        requireDraft(invoice, "Only draft invoices can be edited");
        Customer customer = findCustomer(companyId, request.customerId());

        LocalDate issueDate = request.issueDate() == null
                ? invoice.getIssueDate() : request.issueDate();
        LocalDate dueDate = request.dueDate() == null
                ? issueDate.plusDays(30) : request.dueDate();
        requireValidDates(issueDate, dueDate);

        invoice.updateDraft(customer, issueDate, dueDate);
        applyLines(invoice, request.lines());
        return InvoiceDtos.InvoiceResponse.from(invoice);
    }

    @Transactional
    public void delete(Long companyId, Long invoiceId) {
        Invoice invoice = findOwned(companyId, invoiceId);
        requireDraft(invoice, "Only draft invoices can be deleted");
        invoiceRepository.delete(invoice);
    }

    @Transactional
    public InvoiceDtos.InvoiceResponse send(Long companyId, Long invoiceId) {
        Invoice invoice = findOwned(companyId, invoiceId);
        if (invoice.getStatus() != InvoiceStatus.DRAFT) {
            throw ApiException.conflict("INVALID_TRANSITION",
                    "Only draft invoices can be sent");
        }
        invoice.markSent(nextNumber(companyId, invoice.getIssueDate().getYear()));
        return InvoiceDtos.InvoiceResponse.from(invoice);
    }

    @Transactional
    public InvoiceDtos.InvoiceResponse pay(Long companyId, Long invoiceId) {
        Invoice invoice = findOwned(companyId, invoiceId);
        if (invoice.getStatus() != InvoiceStatus.SENT
                && invoice.getStatus() != InvoiceStatus.OVERDUE) {
            throw ApiException.conflict("INVALID_TRANSITION",
                    "Only sent or overdue invoices can be paid");
        }
        invoice.markPaid();
        return InvoiceDtos.InvoiceResponse.from(invoice);
    }

    @Transactional
    public InvoiceDtos.InvoiceResponse cancel(Long companyId, Long invoiceId) {
        Invoice invoice = findOwned(companyId, invoiceId);
        if (invoice.getStatus() != InvoiceStatus.DRAFT
                && invoice.getStatus() != InvoiceStatus.SENT) {
            throw ApiException.conflict("INVALID_TRANSITION",
                    "Only draft or sent invoices can be cancelled");
        }
        invoice.markCancelled();
        return InvoiceDtos.InvoiceResponse.from(invoice);
    }

    private void applyLines(Invoice invoice,
                            List<InvoiceDtos.LineRequest> requests) {
        List<InvoiceTotalsCalculator.LineInput> inputs = requests.stream()
                .map(request -> new InvoiceTotalsCalculator.LineInput(
                        request.quantity(),
                        request.unitPriceNet(),
                        request.discountOrZero(),
                        request.vatRate().percent()))
                .toList();

        List<InvoiceLine> lines = IntStream.range(0, requests.size())
                .mapToObj(i -> {
                    var request = requests.get(i);
                    return new InvoiceLine(
                            i + 1,
                            request.description(),
                            request.quantity(),
                            request.unitPriceNet(),
                            request.discountOrZero(),
                            request.vatRate().percent(),
                            InvoiceTotalsCalculator.lineNet(inputs.get(i)));
                })
                .toList();

        invoice.replaceLines(lines);
        var totals = InvoiceTotalsCalculator.calculate(inputs);
        invoice.applyTotals(totals.subtotalNet(), totals.vatTotal(),
                totals.totalGross());
    }

    private String nextNumber(Long companyId, int year) {
        String prefix = year + "-";
        int next = invoiceRepository
                .findTopByCompanyIdAndNumberStartingWithOrderByNumberDesc(
                        companyId, prefix)
                .map(invoice -> Integer.parseInt(
                        invoice.getNumber().substring(prefix.length())) + 1)
                .orElse(1);
        return prefix + String.format("%04d", next);
    }

    private Customer findCustomer(Long companyId, Long customerId) {
        return customerRepository.findByIdAndCompanyId(customerId, companyId)
                .orElseThrow(() -> ApiException.notFound(
                        "CUSTOMER_NOT_FOUND", "Customer not found"));
    }

    private Invoice findOwned(Long companyId, Long invoiceId) {
        return invoiceRepository.findByIdAndCompanyId(invoiceId, companyId)
                .orElseThrow(() -> ApiException.notFound(
                        "INVOICE_NOT_FOUND", "Invoice not found"));
    }

    private void requireDraft(Invoice invoice, String message) {
        if (invoice.getStatus() != InvoiceStatus.DRAFT) {
            throw ApiException.conflict("INVOICE_NOT_DRAFT", message);
        }
    }

    private void requireValidDates(LocalDate issueDate, LocalDate dueDate) {
        if (dueDate.isBefore(issueDate)) {
            throw ApiException.badRequest("INVALID_DATES",
                    "Due date cannot be before issue date");
        }
    }
}