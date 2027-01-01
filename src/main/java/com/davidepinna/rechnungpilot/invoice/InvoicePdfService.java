package com.davidepinna.rechnungpilot.invoice;

import com.davidepinna.rechnungpilot.common.Address;
import com.davidepinna.rechnungpilot.common.ApiException;
import com.davidepinna.rechnungpilot.company.Company;
import com.davidepinna.rechnungpilot.customer.Customer;
import com.davidepinna.rechnungpilot.pdf.InvoicePdfGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvoicePdfService {

    private final InvoiceRepository invoiceRepository;
    private final QrBillService qrBillService;

    public InvoicePdfService(InvoiceRepository invoiceRepository,
                             QrBillService qrBillService) {
        this.invoiceRepository = invoiceRepository;
        this.qrBillService = qrBillService;
    }

    public record PdfFile(String filename, byte[] content) {
    }

    @Transactional(readOnly = true)
    public PdfFile pdf(Long companyId, Long invoiceId) {
        Invoice invoice = invoiceRepository
                .findByIdAndCompanyId(invoiceId, companyId)
                .orElseThrow(() -> ApiException.notFound(
                        "INVOICE_NOT_FOUND", "Invoice not found"));
        var qrBill = qrBillService.qrBill(companyId, invoiceId);
        Company company = invoice.getCompany();
        Customer customer = invoice.getCustomer();

        var inputs = invoice.getLines().stream()
                .map(line -> new InvoiceTotalsCalculator.LineInput(
                        line.getQuantity(), line.getUnitPriceNet(),
                        line.getDiscountPercent(), line.getVatRate()))
                .toList();
        var totals = InvoiceTotalsCalculator.calculate(inputs);

        byte[] content = InvoicePdfGenerator.generate(
                new InvoicePdfGenerator.Data(
                        party(company.getName(), company.getAddress()),
                        company.getVatNumber(),
                        party(customer.getName(), customer.getAddress()),
                        invoice.getNumber(),
                        invoice.getIssueDate(),
                        invoice.getDueDate(),
                        invoice.getCurrency(),
                        invoice.getLines().stream()
                                .map(line -> new InvoicePdfGenerator.Line(
                                        line.getDescription(),
                                        line.getQuantity(),
                                        line.getUnitPriceNet(),
                                        line.getDiscountPercent(),
                                        line.getVatRate(),
                                        line.getLineNet()))
                                .toList(),
                        invoice.getSubtotalNet(),
                        totals.vatGroups().stream()
                                .map(group -> new InvoicePdfGenerator.VatGroup(
                                        group.rate(), group.net(), group.vat()))
                                .toList(),
                        invoice.getVatTotal(),
                        invoice.getTotalGross(),
                        company.getIban(),
                        qrBill.reference(),
                        qrBill.payload()));

        return new PdfFile("invoice-" + invoice.getNumber() + ".pdf", content);
    }

    private InvoicePdfGenerator.Party party(String name, Address address) {
        return new InvoicePdfGenerator.Party(
                name, address.getStreet(), address.getBuildingNumber(),
                address.getPostalCode(), address.getCity(),
                address.getCountry());
    }
}