package com.davidepinna.rechnungpilot.qrbill;

public final class IbanValidator {

    private IbanValidator() {
    }

    /** Removes spaces and uppercases. Returns null for null input. */
    public static String normalize(String iban) {
        if (iban == null) {
            return null;
        }
        return iban.replaceAll("\\s+", "").toUpperCase();
    }

    /** Swiss or Liechtenstein IBAN: CH/LI + 19 digits, mod-97 check. */
    public static boolean isValidSwissIban(String iban) {
        String normalized = normalize(iban);
        if (normalized == null || !normalized.matches("^(CH|LI)[0-9]{19}$")) {
            return false;
        }
        return mod97(normalized) == 1;
    }

    /**
     * QR-IBAN: a Swiss IBAN whose bank identifier (IID, positions 5-9)
     * is in the range 30000-31999. Required for QRR references.
     */
    public static boolean isQrIban(String iban) {
        if (!isValidSwissIban(iban)) {
            return false;
        }
        int iid = Integer.parseInt(normalize(iban).substring(4, 9));
        return iid >= 30000 && iid <= 31999;
    }

    /** Groups of 4 for display: CH93 0076 2011 6238 5295 7 */
    public static String format(String iban) {
        String normalized = normalize(iban);
        if (normalized == null) {
            return null;
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < normalized.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                result.append(' ');
            }
            result.append(normalized.charAt(i));
        }
        return result.toString();
    }

    private static int mod97(String iban) {
        String rearranged = iban.substring(4) + iban.substring(0, 4);
        int remainder = 0;
        for (int i = 0; i < rearranged.length(); i++) {
            char c = rearranged.charAt(i);
            if (Character.isDigit(c)) {
                remainder = (remainder * 10 + (c - '0')) % 97;
            } else {
                int value = c - 'A' + 10;
                remainder = (remainder * 10 + value / 10) % 97;
                remainder = (remainder * 10 + value % 10) % 97;
            }
        }
        return remainder;
    }
}