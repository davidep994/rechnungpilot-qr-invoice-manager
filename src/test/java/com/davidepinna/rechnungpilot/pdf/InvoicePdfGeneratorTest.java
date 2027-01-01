package com.davidepinna.rechnungpilot.pdf;

import com.davidepinna.rechnungpilot.qrbill.QrBillPayload;
import com.davidepinna.rechnungpilot.qrbill.ReferenceGenerator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class InvoicePdfGeneratorTest {

    @Test
    void generatesOnePageInvoicePdf() {
        var company = new InvoicePdfGenerator.Party(
                "Cafe Limmat GmbH", "Limmatstrasse", "12",
                "8005", "Zurich", "CH");
        var customer = new InvoicePdfGenerator.Party(
                "Anna Muster", "Bahnhofstrasse", "5",
                "8001", "Zurich", "CH");
        String reference = ReferenceGenerator.qrReference("120260001");
        String payload = QrBillPayload.build(new QrBillPayload.Request(
                "CH44 3199 9123 0008 8901 2",
                new QrBillPayload.Party(company.name(), company.street(),
                        company.buildingNumber(), company.postalCode(),
                        company.city(), company.country()),
                new BigDecimal("207.50"), "CHF",
                new QrBillPayload.Party(customer.name(), customer.street(),
                        customer.buildingNumber(), customer.postalCode(),
                        customer.city(), customer.country()),
                QrBillPayload.ReferenceType.QRR, reference,
                "Invoice 2026-0001"));

        byte[] pdf = InvoicePdfGenerator.generate(new InvoicePdfGenerator.Data(
                company, "CHE-123.456.789", customer, "2026-0001",
                LocalDate.of(2026, 12, 30), LocalDate.of(2027, 1, 29),
                "CHF",
                List.of(
                        new InvoicePdfGenerator.Line("Kaffeeservice",
                                new BigDecimal("30"), new BigDecimal("4.50"),
                                BigDecimal.ZERO, new BigDecimal("8.1"),
                                new BigDecimal("135.00")),
                        new InvoicePdfGenerator.Line("Gipfeli take-away",
                                new BigDecimal("30"), new BigDecimal("2.00"),
                                BigDecimal.ZERO, new BigDecimal("2.6"),
                                new BigDecimal("60.00"))),
                new BigDecimal("195.00"),
                List.of(
                        new InvoicePdfGenerator.VatGroup(
                                new BigDecimal("8.1"), new BigDecimal("135.00"),
                                new BigDecimal("10.94")),
                        new InvoicePdfGenerator.VatGroup(
                                new BigDecimal("2.6"), new BigDecimal("60.00"),
                                new BigDecimal("1.56"))),
                new BigDecimal("12.50"), new BigDecimal("207.50"),
                "CH4431999123000889012", reference, payload));

        String head = new String(pdf, 0, 4, StandardCharsets.US_ASCII);
        assertTrue(head.equals("%PDF"));
        assertTrue(pdf.length > 5000);
    }
}