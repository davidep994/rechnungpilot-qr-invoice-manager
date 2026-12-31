package com.davidepinna.rechnungpilot.qrbill;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QrBillPayloadTest {

    private static final QrBillPayload.Party CAFE = new QrBillPayload.Party(
            "Cafe Limmat GmbH", "Limmatstrasse", "12", "8005", "Zurich", "CH");
    private static final QrBillPayload.Party ANNA = new QrBillPayload.Party(
            "Anna Muster", "Bahnhofstrasse", "5", "8001", "Zurich", "CH");

    @Test
    void buildsCafeLimmatPayloadWith31Lines() {
        String reference = ReferenceGenerator.qrReference("20260001");
        String payload = QrBillPayload.build(new QrBillPayload.Request(
                "CH44 3199 9123 0008 8901 2", CAFE,
                new BigDecimal("207.50"), "CHF", ANNA,
                QrBillPayload.ReferenceType.QRR, reference,
                "Invoice 2026-0001"));

        String[] lines = payload.split("\n", -1);
        assertEquals(31, lines.length);
        assertEquals("SPC", lines[0]);
        assertEquals("0200", lines[1]);
        assertEquals("1", lines[2]);
        assertEquals("CH4431999123000889012", lines[3]);
        assertEquals("S", lines[4]);
        assertEquals("Cafe Limmat GmbH", lines[5]);
        for (int i = 11; i <= 17; i++) {
            assertEquals("", lines[i]);
        }
        assertEquals("207.50", lines[18]);
        assertEquals("CHF", lines[19]);
        assertEquals("Anna Muster", lines[21]);
        assertEquals("QRR", lines[27]);
        assertEquals(reference, lines[28]);
        assertEquals("Invoice 2026-0001", lines[29]);
        assertEquals("EPD", lines[30]);
    }

    @Test
    void scorWithNormalIban() {
        String reference = ReferenceGenerator.scorReference("2026-0001");
        String payload = QrBillPayload.build(new QrBillPayload.Request(
                "CH93 0076 2011 6238 5295 7", CAFE,
                new BigDecimal("207.50"), "CHF", ANNA,
                QrBillPayload.ReferenceType.SCOR, reference, ""));

        assertTrue(payload.contains("\nSCOR\n" + reference + "\n"));
    }

    @Test
    void rejectsMismatchedReferenceAndIban() {
        String qrReference = ReferenceGenerator.qrReference("20260001");
        assertThrows(IllegalArgumentException.class, () ->
                QrBillPayload.build(new QrBillPayload.Request(
                        "CH93 0076 2011 6238 5295 7", CAFE,
                        new BigDecimal("10.00"), "CHF", ANNA,
                        QrBillPayload.ReferenceType.QRR, qrReference, "")));

        assertThrows(IllegalArgumentException.class, () ->
                QrBillPayload.build(new QrBillPayload.Request(
                        "CH44 3199 9123 0008 8901 2", CAFE,
                        new BigDecimal("10.00"), "CHF", ANNA,
                        QrBillPayload.ReferenceType.NON, "", "")));
    }

    @Test
    void rejectsQrIbanInEurAndBadAmount() {
        String reference = ReferenceGenerator.qrReference("20260001");
        assertThrows(IllegalArgumentException.class, () ->
                QrBillPayload.build(new QrBillPayload.Request(
                        "CH44 3199 9123 0008 8901 2", CAFE,
                        new BigDecimal("10.00"), "EUR", ANNA,
                        QrBillPayload.ReferenceType.QRR, reference, "")));

        assertThrows(IllegalArgumentException.class, () ->
                QrBillPayload.build(new QrBillPayload.Request(
                        "CH44 3199 9123 0008 8901 2", CAFE,
                        BigDecimal.ZERO, "CHF", ANNA,
                        QrBillPayload.ReferenceType.QRR, reference, "")));
    }
}