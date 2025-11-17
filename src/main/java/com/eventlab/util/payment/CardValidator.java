package com.eventlab.util.payment;

/**
 * Utility class for validating card numbers in the simulated payment flow.
 * Used both by JavaFX front-end and backend service.
 */
public final class CardValidator {

    private CardValidator() {} // Prevent instantiation

    /** Checks if card number has exactly 16 digits */
    public static boolean hasValidLength(String cardNumber) {
        return cardNumber != null && cardNumber.replaceAll("\\D", "").length() == 16;
    }

    /** Implements Luhn algorithm (standard in real payment systems) */
    public static boolean passesLuhn(String cardNumber) {
        String digits = cardNumber.replaceAll("\\D", "");
        if (digits.length() != 16) return false;

        int sum = 0;
        boolean alternate = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int digit = digits.charAt(i) - '0';
            if (alternate) {
                digit *= 2;
                if (digit > 9) digit = (digit % 10) + 1;
            }
            sum += digit;
            alternate = !alternate;
        }
        return (sum % 10 == 0);
    }

    /**
     * Final validation used by JavaFX and backend.
     * Rules:
     * - Exactly 16 digits
     * - Passes Luhn check
     * - Does NOT end with 0000 → always declined (for testing failed flow)
     * - Ends with 4242 or 1111 → always approved (for testing success)
     */
    public static boolean isValidAndAccepted(String cardNumber) {
        if (cardNumber == null) return false;
        String clean = cardNumber.replaceAll("\\D", "");
        if (clean.length() != 16) return false;
        if (!passesLuhn(clean)) return false;

        String last4 = clean.substring(12);
        if ("0000".equals(last4)) return false;           // Always declined
        if ("4242".equals(last4) || "1111".equals(last4)) return true;  // Always accepted
        return Math.random() > 0.2; // 80% approval rate for other cards
    }
}