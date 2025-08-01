package com.devHub.util;

import java.math.BigDecimal;
import java.time.YearMonth; // Import YearMonth
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ValidationUtil {
    private static final Logger LOGGER = Logger.getLogger(ValidationUtil.class.getName());

    // Regex for a common email format validation
    private static final String EMAIL_REGEX =
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

    // NEW: Regex for common credit card numbers (Visa, MasterCard, Amex, Discover)
    // This is a basic format check and does NOT validate against the Luhn algorithm.
    // For real applications, use a payment processing library or service.
    private static final String CREDIT_CARD_REGEX = "^(?:4[0-9]{12}(?:[0-9]{3})?|5[1-5][0-9]{14}|6(?:011|5[0-9]{2})[0-9]{12}|3[47][0-9]{13}|3(?:0[0-5]|[68][0-9])[0-9]{11}|(?:2131|1800|35\\d{3})\\d{11})$";
    private static final Pattern CREDIT_CARD_PATTERN = Pattern.compile(CREDIT_CARD_REGEX);

    // NEW: Regex for CVV (3 or 4 digits)
    private static final String CVV_REGEX = "^[0-9]{3,4}$";
    private static final Pattern CVV_PATTERN = Pattern.compile(CVV_REGEX);


    /**
     * Validates if a string is not null, not empty, and not just whitespace.
     *
     * @param str The string to validate.
     * @param fieldName The name of the field for logging/error messages.
     * @return true if valid, false otherwise.
     */
    public static boolean isValidString(String str, String fieldName) {
        if (str == null || str.trim().isEmpty()) {
            LOGGER.log(Level.WARNING, "Validation failed: {0} cannot be empty or null.", fieldName);
            return false;
        }
        return true;
    }

    /**
     * Checks if any of the provided string inputs are null, empty, or just whitespace.
     * This is useful for checking multiple required parameters at once.
     *
     * @param inputs Variable number of string arguments to check.
     * @return true if any of the inputs are empty/null/whitespace, false otherwise.
     */
    public static boolean isInputEmpty(String... inputs) {
        if (inputs == null) {
            return true; // Consider null array as empty input
        }
        for (String input : inputs) {
            if (input == null || input.trim().isEmpty()) {
                LOGGER.log(Level.WARNING, "Validation failed: An input string is empty or null.");
                return true;
            }
        }
        return false;
    }


    /**
     * Validates an email address format.
     *
     * @param email The email string to validate.
     * @return true if the email format is valid, false otherwise.
     */
    public static boolean isValidEmail(String email) {
        if (!isValidString(email, "Email")) {
            return false;
        }
        Matcher matcher = EMAIL_PATTERN.matcher(email);
        boolean isValid = matcher.matches();
        if (!isValid) {
            LOGGER.log(Level.WARNING, "Validation failed: Invalid email format for ''{0}''.", email);
        }
        return isValid;
    }

    /**
     * Validates a password's strength based on length.
     * This is a basic check. For stronger validation, consider regex for
     * uppercase, lowercase, numbers, special characters.
     *
     * @param password The password string to validate.
     * @param minLength The minimum required length.
     * @return true if the password meets the minimum length, false otherwise.
     */
    public static boolean isValidPassword(String password, int minLength) {
        if (!isValidString(password, "Password")) {
            return false;
        }
        if (password.length() < minLength) {
            LOGGER.log(Level.WARNING, "Validation failed: Password is too short (min {0} characters).", minLength);
            return false;
        }
        return true;
    }

    /**
     * Validates if a string represents a valid decimal number (e.g., for price).
     *
     * @param decimalStr The string to validate.
     * @return true if the string can be parsed as a positive BigDecimal, false otherwise.
     */
    public static boolean isValidDecimal(String decimalStr) {
        if (!isValidString(decimalStr, "Decimal Value")) {
            return false;
        }
        try {
            BigDecimal value = new BigDecimal(decimalStr);
            if (value.compareTo(BigDecimal.ZERO) <= 0) {
                LOGGER.log(Level.WARNING, "Validation failed: Decimal value ''{0}'' must be positive.", decimalStr);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Validation failed: Invalid decimal format for ''{0}''.", decimalStr);
            return false;
        }
    }

    /**
     * Validates if a string represents a valid product rating (integer between 1 and 5).
     *
     * @param ratingStr The string to validate.
     * @return true if the string can be parsed as an integer between 1 and 5 (inclusive), false otherwise.
     */
    public static boolean isValidRating(String ratingStr) {
        if (!isValidString(ratingStr, "Rating")) {
            return false;
        }
        try {
            int rating = Integer.parseInt(ratingStr);
            if (rating < 1 || rating > 5) {
                LOGGER.log(Level.WARNING, "Validation failed: Rating ''{0}'' must be between 1 and 5.", ratingStr);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Validation failed: Invalid integer format for rating ''{0}''.", ratingStr);
            return false;
        }
    }

    /**
     * **NEW METHOD**
     * Validates if a credit card number string matches a common pattern.
     * This is a basic regex check and DOES NOT include Luhn algorithm validation.
     *
     * @param cardNumber The credit card number string to validate.
     * @return true if the format is valid, false otherwise.
     */
    public static boolean isValidCreditCardNumber(String cardNumber) {
        if (!isValidString(cardNumber, "Credit Card Number")) {
            return false;
        }
        boolean isValid = CREDIT_CARD_PATTERN.matcher(cardNumber.replaceAll("[\\s-]", "")).matches(); // Remove spaces/dashes
        if (!isValid) {
            LOGGER.log(Level.WARNING, "Validation failed: Invalid credit card number format.");
        }
        return isValid;
    }

    /**
     * **NEW METHOD**
     * Validates if an expiry date string (MM/YY or MM/YYYY) is valid and in the future.
     *
     * @param expiryDate The expiry date string (e.g., "12/25" or "01/2026").
     * @return true if the expiry date is valid and in the future, false otherwise.
     */
    public static boolean isValidExpiryDate(String expiryDate) {
        if (!isValidString(expiryDate, "Expiry Date")) {
            return false;
        }

        // Patterns for MM/YY and MM/YYYY
        Pattern patternMMYY = Pattern.compile("^(0[1-9]|1[0-2])/([0-9]{2})$");
        Pattern patternMMYYYY = Pattern.compile("^(0[1-9]|1[0-2])/([0-9]{4})$");

        Matcher matcherMMYY = patternMMYY.matcher(expiryDate);
        Matcher matcherMMYYYY = patternMMYYYY.matcher(expiryDate);

        YearMonth cardExp = null;
        if (matcherMMYY.matches()) {
            int month = Integer.parseInt(matcherMMYY.group(1));
            int year = Integer.parseInt("20" + matcherMMYY.group(2)); // Assuming 20XX for 2-digit year
            cardExp = YearMonth.of(year, month);
        } else if (matcherMMYYYY.matches()) {
            int month = Integer.parseInt(matcherMMYYYY.group(1));
            int year = Integer.parseInt(matcherMMYYYY.group(2));
            cardExp = YearMonth.of(year, month);
        } else {
            LOGGER.log(Level.WARNING, "Validation failed: Invalid expiry date format ''{0}''. Expected MM/YY or MM/YYYY.", expiryDate);
            return false;
        }

        // Check if expiry date is in the future
        YearMonth now = YearMonth.now();
        boolean isValid = cardExp.isAfter(now);
        if (!isValid) {
            LOGGER.log(Level.WARNING, "Validation failed: Expiry date ''{0}'' is not in the future.", expiryDate);
        }
        return isValid;
    }

    /**
     * **NEW METHOD**
     * Validates if a CVV (Card Verification Value) string is 3 or 4 digits.
     *
     * @param cvv The CVV string to validate.
     * @return true if the CVV is valid, false otherwise.
     */
    public static boolean isValidCVV(String cvv) {
        if (!isValidString(cvv, "CVV")) {
            return false;
        }
        boolean isValid = CVV_PATTERN.matcher(cvv).matches();
        if (!isValid) {
            LOGGER.log(Level.WARNING, "Validation failed: Invalid CVV format (must be 3 or 4 digits).");
        }
        return isValid;
    }

    /**
     * Validates if an integer is positive (greater than 0).
     *
     * @param value The integer to validate.
     * @param fieldName The name of the field for logging.
     * @return true if positive, false otherwise.
     */
    public static boolean isPositive(int value, String fieldName) {
        if (value <= 0) {
            LOGGER.log(Level.WARNING, "Validation failed: {0} must be positive. Value: {1}", new Object[]{fieldName, value});
            return false;
        }
        return true;
    }

    /**
     * Validates if a BigDecimal value is positive (greater than 0).
     *
     * @param value The BigDecimal to validate.
     * @param fieldName The name of the field for logging.
     * @return true if positive, false otherwise.
     */
    public static boolean isPositive(java.math.BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            LOGGER.log(Level.WARNING, "Validation failed: {0} must be positive. Value: {1}", new Object[]{fieldName, value});
            return false;
        }
        return true;
    }

    /**
     * Converts a string parameter to an int, returning a default value if invalid.
     * @param param The string parameter.
     * @param defaultValue The default value if parsing fails.
     * @param paramName The name of the parameter for logging.
     * @return The parsed int or default value.
     */
    public static int parseIntOrDefault(String param, int defaultValue, String paramName) {
        if (param == null || param.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(param);
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid integer format for parameter ''{0}'': ''{1}''. Using default value {2}.",
                    new Object[]{paramName, param, defaultValue});
            return defaultValue;
        }
    }

    /**
     * Converts a string parameter to a BigDecimal, returning null if invalid.
     * @param param The string parameter.
     * @param paramName The name of the parameter for logging.
     * @return The parsed BigDecimal or null.
     */
    public static java.math.BigDecimal parseBigDecimalOrNull(String param, String paramName) {
        if (param == null || param.trim().isEmpty()) {
            return null;
        }
        try {
            return new java.math.BigDecimal(param);
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid BigDecimal format for parameter ''{0}'': ''{1}''. Returning null.",
                    new Object[]{paramName, param});
            return null;
        }
    }
}