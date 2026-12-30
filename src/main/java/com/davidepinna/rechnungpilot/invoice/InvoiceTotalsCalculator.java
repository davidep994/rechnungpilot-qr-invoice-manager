package com.davidepinna.rechnungpilot.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class InvoiceTotalsCalculator {

    private InvoiceTotalsCalculator() {
    }

    public record LineInput(BigDecimal quantity, BigDecimal unitPriceNet,
                            BigDecimal discountPercent, BigDecimal vatRate) {
    }

    public record VatGroup(BigDecimal rate, BigDecimal net, BigDecimal vat) {
    }

    public record Totals(BigDecimal subtotalNet, List<VatGroup> vatGroups,
                         BigDecimal vatTotal, BigDecimal totalGross) {
    }

    public static BigDecimal lineNet(LineInput line) {
        BigDecimal gross = line.quantity().multiply(line.unitPriceNet());
        BigDecimal discountFactor = BigDecimal.ONE.subtract(
                line.discountPercent().movePointLeft(2));
        return round(gross.multiply(discountFactor));
    }

    public static Totals calculate(List<LineInput> lines) {
        Map<BigDecimal, BigDecimal> netByRate = new LinkedHashMap<>();
        BigDecimal subtotalNet = BigDecimal.ZERO;

        for (LineInput line : lines) {
            BigDecimal net = lineNet(line);
            subtotalNet = subtotalNet.add(net);
            netByRate.merge(line.vatRate(), net, BigDecimal::add);
        }

        List<VatGroup> groups = netByRate.entrySet().stream()
                .map(entry -> new VatGroup(
                        entry.getKey(),
                        round(entry.getValue()),
                        round(entry.getValue()
                                .multiply(entry.getKey())
                                .movePointLeft(2))))
                .toList();

        BigDecimal vatTotal = groups.stream()
                .map(VatGroup::vat)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new Totals(
                round(subtotalNet),
                groups,
                round(vatTotal),
                round(subtotalNet.add(vatTotal)));
    }

    private static BigDecimal round(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}