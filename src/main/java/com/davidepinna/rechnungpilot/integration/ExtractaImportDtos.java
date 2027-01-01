package com.davidepinna.rechnungpilot.integration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class ExtractaImportDtos {
    private ExtractaImportDtos() {}

    public record Request(
            @NotBlank String externalSource,
            @NotBlank String externalDocumentId,
            @NotNull @Valid Customer customer,
            String invoiceNumber,
            String issueDate,
            LocalDate dueDate,
            String currency,
            Payment payment,
            @NotEmpty @Valid List<Line> lines,
            @NotNull @Valid Totals totals) {}

    public record Customer(@NotBlank String name, String externalId) {}
    public record Payment(String iban, String qrIban, String reference, String referenceType) {}
    public record Line(@NotBlank String description, @NotNull BigDecimal unitPrice,
                       @NotNull Integer quantity, BigDecimal lineTotal) {}
    public record Totals(@NotNull BigDecimal netAmount, @NotNull BigDecimal vatAmount,
                         @NotNull BigDecimal grossAmount) {}
    public record Response(Long invoiceId, String status, BigDecimal totalGross,
                           String externalSource, String externalDocumentId, boolean replayed) {}
}
