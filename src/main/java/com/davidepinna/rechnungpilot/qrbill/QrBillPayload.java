package com.davidepinna.rechnungpilot.qrbill;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public final class QrBillPayload {

    private QrBillPayload() {
    }

    public enum ReferenceType {
        QRR, SCOR, NON
    }

    public record Party(String name, String street, String buildingNumber,
                        String postalCode, String city, String country) {
    }

    public record Request(String iban, Party creditor, BigDecimal amount,
                          String currency, Party debtor,
                          ReferenceType referenceType, String reference,
                          String message) {
    }

    public static String build(Request request) {
        String iban = IbanValidator.normalize(request.iban());
        if (!IbanValidator.isValidSwissIban(iban)) {
            throw new IllegalArgumentException("Invalid Swiss IBAN");
        }
        boolean qrIban = IbanValidator.isQrIban(iban);
        validateReference(qrIban, request);
        validateParty(request.creditor(), "creditor");
        if (request.debtor() != null) {
            validateParty(request.debtor(), "debtor");
        }
        String currency = request.currency() == null
                ? "CHF" : request.currency().toUpperCase();
        if (!currency.equals("CHF") && !currency.equals("EUR")) {
            throw new IllegalArgumentException("Currency must be CHF or EUR");
        }
        if (qrIban && !currency.equals("CHF")) {
            throw new IllegalArgumentException(
                    "QR-IBAN with QR reference is CHF only");
        }
        String amount = formatAmount(request.amount());
        String message = request.message() == null ? "" : request.message().trim();
        if (message.length() > 140) {
            throw new IllegalArgumentException("Message exceeds 140 characters");
        }

        List<String> lines = new ArrayList<>();
        lines.add("SPC");
        lines.add("0200");
        lines.add("1");
        lines.add(iban);
        addParty(lines, request.creditor());
        for (int i = 0; i < 7; i++) {
            lines.add("");
        }
        lines.add(amount);
        lines.add(currency);
        if (request.debtor() == null) {
            for (int i = 0; i < 7; i++) {
                lines.add("");
            }
        } else {
            addParty(lines, request.debtor());
        }
        lines.add(request.referenceType().name());
        lines.add(request.reference() == null ? "" : request.reference());
        lines.add(message);
        lines.add("EPD");

        String payload = String.join("\n", lines);
        if (payload.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 997) {
            throw new IllegalArgumentException("Payload exceeds 997 bytes");
        }
        return payload;
    }

    private static void validateReference(boolean qrIban, Request request) {
        switch (request.referenceType()) {
            case QRR -> {
                if (!qrIban) {
                    throw new IllegalArgumentException(
                            "QRR reference requires a QR-IBAN");
                }
                if (!ReferenceGenerator.isValidQrReference(request.reference())) {
                    throw new IllegalArgumentException("Invalid QR reference");
                }
            }
            case SCOR -> {
                if (qrIban) {
                    throw new IllegalArgumentException(
                            "SCOR reference requires a normal IBAN");
                }
                if (!ReferenceGenerator.isValidScorReference(request.reference())) {
                    throw new IllegalArgumentException("Invalid SCOR reference");
                }
            }
            case NON -> {
                if (qrIban) {
                    throw new IllegalArgumentException(
                            "QR-IBAN requires a QRR reference");
                }
                if (request.reference() != null
                        && !request.reference().isBlank()) {
                    throw new IllegalArgumentException(
                            "NON reference type requires an empty reference");
                }
            }
        }
    }

    private static void validateParty(Party party, String label) {
        if (party == null) {
            throw new IllegalArgumentException(label + " is required");
        }
        requireMax(party.name(), 70, label + " name");
        requireMax(party.street(), 70, label + " street");
        requireMax(party.buildingNumber(), 16, label + " building number");
        requireMax(party.postalCode(), 16, label + " postal code");
        requireMax(party.city(), 35, label + " city");
        if (party.name() == null || party.name().isBlank()
                || party.postalCode() == null || party.postalCode().isBlank()
                || party.city() == null || party.city().isBlank()
                || party.country() == null
                || !party.country().matches("[A-Z]{2}")) {
            throw new IllegalArgumentException(
                    label + " name, postal code, city and country are required");
        }
    }

    private static void requireMax(String value, int max, String label) {
        if (value != null && value.length() > max) {
            throw new IllegalArgumentException(label + " exceeds " + max);
        }
    }

    private static void addParty(List<String> lines, Party party) {
        lines.add("S");
        lines.add(value(party.name()));
        lines.add(value(party.street()));
        lines.add(value(party.buildingNumber()));
        lines.add(value(party.postalCode()));
        lines.add(value(party.city()));
        lines.add(value(party.country()));
    }

    private static String value(String value) {
        return value == null ? "" : value.trim();
    }

    private static String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "";
        }
        BigDecimal scaled = amount.setScale(2, RoundingMode.HALF_UP);
        if (scaled.compareTo(new BigDecimal("0.01")) < 0
                || scaled.compareTo(new BigDecimal("999999999.99")) > 0) {
            throw new IllegalArgumentException(
                    "Amount must be between 0.01 and 999999999.99");
        }
        return scaled.toPlainString();
    }
}