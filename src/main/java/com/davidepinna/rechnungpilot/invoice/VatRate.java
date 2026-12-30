package com.davidepinna.rechnungpilot.invoice;

import java.math.BigDecimal;

public enum VatRate {
    STANDARD(new BigDecimal("8.1")),
    REDUCED(new BigDecimal("2.6")),
    ACCOMMODATION(new BigDecimal("3.8")),
    ZERO(BigDecimal.ZERO);

    private final BigDecimal percent;

    VatRate(BigDecimal percent) {
        this.percent = percent;
    }

    public BigDecimal percent() {
        return percent;
    }
}