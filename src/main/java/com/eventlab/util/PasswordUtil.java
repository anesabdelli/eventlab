package com.eventlab.util;

import org.mindrot.jbcrypt.BCrypt;
import java.util.regex.Pattern;

/**
 * Utility class for password validation and hashing
 * Uses BCrypt for secure password hashing
 */
public class PasswordUtil {

    /**
     * Password must contain:
     * - At least 8 characters
     * - At least 1 digit
     * - At least 1 letter (uppercase or lowercase)
     * - At least 1 special character (@#$%^&+=!)
     * - No whitespace
     */
    private static final String PASSWORD_PATTERN =
            "^(?=.*[0-9])(?=.*[a-zA-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$";

    private static final Pattern pattern = Pattern.compile(PASSWORD_PATTERN);

    /**
     * Validates password format
     *
     * @param password the password to validate
     * @return true if password meets requirements, false otherwise
     */
    public static boolean isValidPassword(String password) {
        if (password == null) {
            return false;
        }
        return pattern.matcher(password).matches();
    }

    /**
     * Hashes a plain text password using BCrypt
     *
     * @param plainPassword the plain text password
     * @return the hashed password
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    /**
     * Verifies if a plain text password matches a hashed password
     *
     * @param plainPassword the plain text password to check
     * @param hashedPassword the hashed password to compare against
     * @return true if passwords match, false otherwise
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Returns password requirements as a formatted string
     *
     * @return password requirements message
     */
    public static String getPasswordRequirements() {
        return "Password must contain:\n" +
                "- At least 8 characters\n" +
                "- At least 1 digit\n" +
                "- At least 1 letter\n" +
                "- At least 1 special character (@#$%^&+=!)";
    }

    /**
     * Calculates password strength (0-100)
     *
     * @param password the password to evaluate
     * @return strength score from 0 to 100
     */
    public static int calculatePasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }

        int strength = 0;

        // Length bonus
        if (password.length() >= 8) strength += 20;
        if (password.length() >= 12) strength += 10;
        if (password.length() >= 16) strength += 10;

        // Character variety bonus
        if (password.matches(".*[a-z].*")) strength += 15; // lowercase
        if (password.matches(".*[A-Z].*")) strength += 15; // uppercase
        if (password.matches(".*[0-9].*")) strength += 15; // digit
        if (password.matches(".*[@#$%^&+=!].*")) strength += 15; // special char

        return Math.min(strength, 100);
    }
}