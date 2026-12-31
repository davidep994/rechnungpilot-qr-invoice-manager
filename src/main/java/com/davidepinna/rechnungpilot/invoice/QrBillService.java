package com.davidepinna.rechnungpilot.invoice;

import com.davidepinna.rechnungpilot.common.Address;
import com.davidepinna.rechnungpilot.common.ApiException;
import com.davidepinna.rechnungpilot.company.Company;
import com.davidepinna.rechnungpilot.customer.Customer;
import com.davidepinna.rechnungpilot.qrbill.IbanValidator;
import com.davidepinna.rechnungpilot.qrbill.QrBillPayload;
import com.davidepinna.rechnungpilot.qrbill.QrCodeGenerator;
import com.davidepinna.rechnungpilot.qrbill.ReferenceGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QrBillService {

    private final InvoiceRepository invoiceRepository;

    public QrBillService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public record QrBillResponse(
            Long invoiceId,
            String invoiceNumber,
            QrBillPayload.ReferenceType referenceType,
            String reference,
            String payload) {
    }

    @Transactional(readOnly = true)
    public QrBillResponse qrBill(Long companyId, Long invoiceId) {
        Invoice invoice = findOwned(companyId, invoiceId);
        if (invoice.getNumber() == null) {
            throw ApiException.conflict("INVOICE_NOT_SENT",
                    "Send the invoice before generating its QR-bill");
        }

        Company company = invoice.getCompany();
        Customer customer = invoice.getCustomer();
        boolean qrIban = IbanValidator.isQrIban(company.getIban());

        QrBillPayload.ReferenceType referenceType = qrIban
                ? QrBillPayload.ReferenceType.QRR
                : QrBillPayload.ReferenceType.SCOR;
        String reference = qrIban
                ? ReferenceGenerator.qrReference(
                companyId + invoice.getNumber().replace("-", ""))
                : ReferenceGenerator.scorReference(invoice.getNumber());

        String payload = QrBillPayload.build(new QrBillPayload.Request(
                company.getIban(),
                party(company.getName(), company.getAddress()),
                invoice.getTotalGross(),
                invoice.getCurrency(),
                party(customer.getName(), customer.getAddress()),
                referenceType,
                reference,
                "Invoice " + invoice.getNumber()));

        return new QrBillResponse(
                invoice.getId(), invoice.getNumber(),
                referenceType, reference, payload);
    }

    @Transactional(readOnly = true)
    public byte[] qrCodePng(Long companyId, Long invoiceId) {
        return QrCodeGenerator.png(qrBill(companyId, invoiceId).payload(), 512);
    }

    private Invoice findOwned(Long companyId, Long invoiceId) {
        return invoiceRepository.findByIdAndCompanyId(invoiceId, companyId)
                .orElseThrow(() -> ApiException.notFound(
                        "INVOICE_NOT_FOUND", "Invoice not found"));
    }

    private QrBillPayload.Party party(String name, Address address) {
        return new QrBillPayload.Party(
                name,
                address.getStreet(),
                address.getBuildingNumber(),
                address.getPostalCode(),
                address.getCity(),
                address.getCountry());
    }
}