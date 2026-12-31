package com.davidepinna.rechnungpilot.qrbill;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReferenceGeneratorTest {

    @Test
    void sixExampleQrReference() {
        String reference = ReferenceGenerator
                .qrReference("21000000000313947143000901");

        assertEquals("210000000003139471430009017", reference);
        assertTrue(ReferenceGenerator.isValidQrReference(reference));
    }

    @Test
    void qrReferencePadsWithLeadingZeros() {
        String reference = ReferenceGenerator.qrReference("20260001");

        assertEquals(27, reference.length());
        assertTrue(reference.startsWith("00000000000000000020260001"));
        assertTrue(ReferenceGenerator.isValidQrReference(reference));
    }

    @Test
    void qrReferenceRejectsWrongCheckDigitAndAllZeros() {
        assertFalse(ReferenceGenerator
                .isValidQrReference("210000000003139471430009018"));
        assertThrows(IllegalArgumentException.class,
                () -> ReferenceGenerator.qrReference("0"));
        assertThrows(IllegalArgumentException.class,
                () -> ReferenceGenerator.qrReference("ABC"));
    }

    @Test
    void sixExampleScorReference() {
        String reference = ReferenceGenerator.scorReference("539007547034");

        assertEquals("RF18539007547034", reference);
        assertTrue(ReferenceGenerator.isValidScorReference(reference));
    }

    @Test
    void scorReferenceFromInvoiceNumber() {
        String reference = ReferenceGenerator.scorReference("2026-0001");

        assertTrue(reference.startsWith("RF"));
        assertTrue(reference.endsWith("20260001"));
        assertTrue(ReferenceGenerator.isValidScorReference(reference));
        assertFalse(ReferenceGenerator
                .isValidScorReference(reference + "X"));
    }
}