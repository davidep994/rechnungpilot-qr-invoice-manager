package com.davidepinna.rechnungpilot.invoice;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InvoiceTotalsCalculatorTest {

    private static InvoiceTotalsCalculator.LineInput line(
            String quantity, String unitPrice, String discount, VatRate rate) {
        return new InvoiceTotalsCalculator.LineInput(
                new BigDecimal(quantity),
                new BigDecimal(unitPrice),
                new BigDecimal(discount),
                rate.percent());
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "expected " + expected + " but was " + actual);
    }

    @Test
    void cafeLimmatDemoInvoiceTotals20750() {
        var totals = InvoiceTotalsCalculator.calculate(List.of(
                line("30", "4.50", "0", VatRate.STANDARD),
                line("30", "2.00", "0", VatRate.REDUCED)));

        assertMoney("195.00", totals.subtotalNet());
        assertMoney("12.50", totals.vatTotal());
        assertMoney("207.50", totals.totalGross());
        assertEquals(2, totals.vatGroups().size());
        assertMoney("10.94", totals.vatGroups().get(0).vat());
        assertMoney("1.56", totals.vatGroups().get(1).vat());
    }

    @Test
    void halfCentRoundsHalfUp() {
        var totals = InvoiceTotalsCalculator.calculate(List.of(
                line("1", "135.00", "0", VatRate.STANDARD)));

        assertMoney("10.94", totals.vatTotal());
        assertMoney("145.94", totals.totalGross());
    }

    @Test
    void discountReducesLineNet() {
        var totals = InvoiceTotalsCalculator.calculate(List.of(
                line("10", "10.00", "10", VatRate.STANDARD)));

        assertMoney("90.00", totals.subtotalNet());
        assertMoney("7.29", totals.vatTotal());
        assertMoney("97.29", totals.totalGross());
    }

    @Test
    void fractionalQuantityAndZeroRate() {
        var totals = InvoiceTotalsCalculator.calculate(List.of(
                line("1.5", "80.00", "0", VatRate.ZERO)));

        assertMoney("120.00", totals.subtotalNet());
        assertMoney("0.00", totals.vatTotal());
        assertMoney("120.00", totals.totalGross());
    }

    @Test
    void sameRateLinesAreGroupedBeforeVat() {
        var totals = InvoiceTotalsCalculator.calculate(List.of(
                line("1", "0.05", "0", VatRate.STANDARD),
                line("1", "0.05", "0", VatRate.STANDARD)));

        assertEquals(1, totals.vatGroups().size());
        assertMoney("0.10", totals.subtotalNet());
        assertMoney("0.01", totals.vatTotal());
    }
}