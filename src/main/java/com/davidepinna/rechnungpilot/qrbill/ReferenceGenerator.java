package com.davidepinna.rechnungpilot.qrbill;

public final class ReferenceGenerator {

    private static final int[] MOD10_TABLE = {0, 9, 4, 6, 8, 7, 3, 5, 2, 1};

    private ReferenceGenerator() {
    }

    public static String qrReference(String base) {
        String digits = base == null ? "" : base.replaceAll("\\s", "");
        if (!digits.matches("[0-9]{1,26}")) {
            throw new IllegalArgumentException(
                    "QR reference base must be 1 to 26 digits");
        }
        String padded = "0".repeat(26 - digits.length()) + digits;
        if (padded.chars().allMatch(c -> c == '0')) {
            throw new IllegalArgumentException(
                    "QR reference must not be all zeros");
        }
        return padded + qrCheckDigit(padded);
    }

    public static boolean isValidQrReference(String reference) {
        if (reference == null || !reference.matches("[0-9]{27}")) {
            return false;
        }
        String base = reference.substring(0, 26);
        return !base.chars().allMatch(c -> c == '0')
                && reference.charAt(26) - '0' == qrCheckDigit(base);
    }

    public static String scorReference(String base) {
        String body = base == null ? ""
                : base.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        if (!body.matches("[A-Z0-9]{1,21}")) {
            throw new IllegalArgumentException(
                    "SCOR reference base must be 1 to 21 alphanumeric characters");
        }
        int remainder = mod97(body + "RF00");
        int check = 98 - remainder;
        return "RF" + String.format("%02d", check) + body;
    }

    public static boolean isValidScorReference(String reference) {
        if (reference == null
                || !reference.matches("RF[0-9]{2}[A-Z0-9]{1,21}")) {
            return false;
        }
        String rearranged = reference.substring(4) + reference.substring(0, 4);
        return mod97(rearranged) == 1;
    }

    private static int qrCheckDigit(String base26) {
        int carry = 0;
        for (char c : base26.toCharArray()) {
            carry = MOD10_TABLE[(carry + (c - '0')) % 10];
        }
        return (10 - carry) % 10;
    }

    private static int mod97(String value) {
        int remainder = 0;
        for (char c : value.toCharArray()) {
            if (Character.isDigit(c)) {
                remainder = (remainder * 10 + (c - '0')) % 97;
            } else {
                int number = c - 'A' + 10;
                remainder = (remainder * 10 + number / 10) % 97;
                remainder = (remainder * 10 + number % 10) % 97;
            }
        }
        return remainder;
    }
}