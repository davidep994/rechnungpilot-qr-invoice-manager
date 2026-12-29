package com.davidepinna.rechnungpilot.qrbill;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IbanValidatorTest {

    // Well-known valid Swiss IBAN example
    private static final String VALID_IBAN = "CH9300762011623852957";
    // SIX example QR-IBAN (IID 31999, inside the QR range)
    private static final String VALID_QR_IBAN = "CH4431999123000889012";

    @Test
    void acceptsValidSwissIban() {
        assertTrue(IbanValidator.isValidSwissIban(VALID_IBAN));
    }

    @Test
    void acceptsIbanWithSpaces() {
        assertTrue(IbanValidator.isValidSwissIban("CH93 0076 2011 6238 5295 7"));
    }

    @Test
    void rejectsWrongCheckDigits() {
        assertFalse(IbanValidator.isValidSwissIban("CH9400762011623852957"));
    }

    @Test
    void rejectsForeignIban() {
        assertFalse(IbanValidator.isValidSwissIban("DE89370400440532013000"));
    }

    @Test
    void rejectsTooShortAndNull() {
        assertFalse(IbanValidator.isValidSwissIban("CH930076201162385295"));
        assertFalse(IbanValidator.isValidSwissIban(null));
        assertFalse(IbanValidator.isValidSwissIban(""));
    }

    @Test
    void detectsQrIban() {
        assertTrue(IbanValidator.isQrIban(VALID_QR_IBAN));
    }

    @Test
    void normalIbanIsNotQrIban() {
        assertFalse(IbanValidator.isQrIban(VALID_IBAN));
    }

    @Test
    void invalidIbanIsNotQrIban() {
        assertFalse(IbanValidator.isQrIban("CH4531999123000889012"));
    }

    @Test
    void formatsInGroupsOfFour() {
        assertEquals("CH93 0076 2011 6238 5295 7", IbanValidator.format(VALID_IBAN));
    }
}