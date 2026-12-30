package com.davidepinna.rechnungpilot.invoice;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class InvoiceDtos {

    private InvoiceDtos() {
    }

    public record LineRequest(
            @NotBlank @Size(max = 255) String description,
            @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal quantity,
            @NotNull @DecimalMin("0") BigDecimal unitPriceNet,
            @DecimalMin("0") @DecimalMax("100") BigDecimal discountPercent,
            @NotNull VatRate vatRate) {

        public BigDecimal discountOrZero() {
            return discountPercent == null ? BigDecimal.ZERO : discountPercent;
        }
    }

    public record InvoiceRequest(
            @NotNull Long customerId,
            LocalDate issueDate,
            LocalDate dueDate,
            @NotEmpty @Valid List<LineRequest> lines) {
    }

    public record LineResponse(
            Long id,
            int position,
            String description,
            BigDecimal quantity,
            BigDecimal unitPriceNet,
            BigDecimal discountPercent,
            BigDecimal vatRate,
            BigDecimal lineNet) {

        public static LineResponse from(InvoiceLine line) {
            return new LineResponse(
                    line.getId(),
                    line.getPosition(),
                    line.getDescription(),
                    line.getQuantity(),
                    line.getUnitPriceNet(),
                    line.getDiscountPercent(),
                    line.getVatRate(),
                    line.getLineNet());
        }
    }

    public record VatGroupResponse(BigDecimal rate, BigDecimal net, BigDecimal vat) {
    }

    public record InvoiceResponse(
            Long id,
            String number,
            InvoiceStatus status,
            String currency,
            Long customerId,
            String customerName,
            LocalDate issueDate,
            LocalDate dueDate,
            BigDecimal subtotalNet,
            List<VatGroupResponse> vatGroups,
            BigDecimal vatTotal,
            BigDecimal totalGross,
            List<LineResponse> lines) {

        public static InvoiceResponse from(Invoice invoice) {
            var inputs = invoice.getLines().stream()
                    .map(line -> new InvoiceTotalsCalculator.LineInput(
                            line.getQuantity(),
                            line.getUnitPriceNet(),
                            line.getDiscountPercent(),
                            line.getVatRate()))
                    .toList();
            var totals = InvoiceTotalsCalculator.calculate(inputs);

            return new InvoiceResponse(
                    invoice.getId(),
                    invoice.getNumber(),
                    invoice.getStatus(),
                    invoice.getCurrency(),
                    invoice.getCustomer().getId(),
                    invoice.getCustomer().getName(),
                    invoice.getIssueDate(),
                    invoice.getDueDate(),
                    invoice.getSubtotalNet(),
                    totals.vatGroups().stream()
                            .map(group -> new VatGroupResponse(
                                    group.rate(), group.net(), group.vat()))
                            .toList(),
                    invoice.getVatTotal(),
                    invoice.getTotalGross(),
                    invoice.getLines().stream()
                            .map(LineResponse::from)
                            .toList());
        }
    }
}