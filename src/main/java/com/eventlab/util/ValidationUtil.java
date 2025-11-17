package com.eventlab.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * Utility class for validating various input data
 * Provides validation methods for emails, dates, numbers, etc.
 */
public class ValidationUtil {

    /**
     * Email validation pattern (RFC 5322 simplified)
     */
    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    private static final Pattern emailPattern = Pattern.compile(EMAIL_PATTERN);

    /**
     * Validates email format
     *
     * @param email the email address to validate
     * @return true if email is valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        return emailPattern.matcher(email).matches();
    }

    /**
     * Validates that a date is in the future
     *
     * @param date the date to validate
     * @return true if date is after today, false otherwise
     */
    public static boolean isFutureDate(LocalDate date) {
        if (date == null) {
            return false;
        }
        return date.isAfter(LocalDate.now());
    }

    /**
     * Validates that a datetime is in the future
     *
     * @param dateTime the datetime to validate
     * @return true if datetime is after now, false otherwise
     */
    public static boolean isFutureDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return false;
        }
        return dateTime.isAfter(LocalDateTime.now());
    }

    /**
     * Validates that a quantity is positive
     *
     * @param quantity the quantity to validate
     * @return true if quantity > 0, false otherwise
     */
    public static boolean isPositiveQuantity(int quantity) {
        return quantity > 0;
    }

    /**
     * Validates that a string is not null or empty
     *
     * @param value the string to validate
     * @return true if string is not null and not empty (after trimming)
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validates that a price is positive
     *
     * @param price the price to validate
     * @return true if price > 0, false otherwise
     */
    public static boolean isPositivePrice(double price) {
        return price > 0;
    }

    /**
     * Validates credit card number format (simplified Luhn algorithm)
     *
     * @param cardNumber the card number to validate (can contain spaces)
     * @return true if card number is valid, false otherwise
     */
    public static boolean isValidCardNumber(String cardNumber) {
        if (cardNumber == null) {
            return false;
        }

        // Remove all spaces and dashes
        String cleaned = cardNumber.replaceAll("[\\s-]", "");

        // Check if it contains only digits and has 13-19 digits
        if (!cleaned.matches("\\d{13,19}")) {
            return false;
        }

        // Simple Luhn algorithm check
        return luhnCheck(cleaned);
    }

    /**
     * Luhn algorithm for credit card validation
     *
     * @param cardNumber the card number (digits only)
     * @return true if valid according to Luhn algorithm
     */
    private static boolean luhnCheck(String cardNumber) {
        int sum = 0;
        boolean alternate = false;

        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(cardNumber.charAt(i));

            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit % 10) + 1;
                }
            }

            sum += digit;
            alternate = !alternate;
        }

        return (sum % 10 == 0);
    }

    /**
     * Validates username format (3-20 alphanumeric characters)
     *
     * @param username the username to validate
     * @return true if username is valid, false otherwise
     */
    public static boolean isValidUsername(String username) {
        if (username == null) {
            return false;
        }
        return username.matches("^[a-zA-Z0-9_]{3,20}$");
    }

    /**
     * Validates that a string length is within specified range
     *
     * @param value the string to validate
     * @param minLength minimum length
     * @param maxLength maximum length
     * @return true if length is within range, false otherwise
     */
    public static boolean isLengthValid(String value, int minLength, int maxLength) {
        if (value == null) {
            return false;
        }
        int length = value.trim().length();
        return length >= minLength && length <= maxLength;
    }

    /**
     * Validates phone number format (international format)
     *
     * @param phoneNumber the phone number to validate
     * @return true if phone number is valid, false otherwise
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) {
            return false;
        }
        // Remove all non-digit characters
        String cleaned = phoneNumber.replaceAll("[^0-9]", "");
        // Check if it has 10-15 digits
        return cleaned.matches("\\d{10,15}");
    }
}