package com.devHub.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;

// IMPORTANT SECURITY NOTE:
// This PasswordUtil uses SHA-256 for demonstration.
// FOR PRODUCTION APPLICATIONS, THIS IS INSUFFICIENT FOR PASSWORD SECURITY.
// Please use a strong, adaptive, slow hashing algorithm like BCrypt, Scrypt, or Argon2.
// Recommended Java libraries:
// - jBCrypt: https://www.mindrot.org/projects/jBCrypt/ (simple to integrate)
// - Spring Security's BCryptPasswordEncoder (if using Spring Framework)
// - OWASP ESAPI (provides various security utilities, including password hashing)

public class PasswordUtil {
    private static final Logger LOGGER = Logger.getLogger(PasswordUtil.class.getName());
    private static final String ALGORITHM = "SHA-256"; // FOR DEMONSTRATION ONLY

    /**
     * Hashes a plain text password using SHA-256 and a random salt.
     * This method is for demonstration and DOES NOT provide sufficient security for production passwords.
     *
     * @param plainPassword The plain text password.
     * @return A Base64 encoded string of "salt:hashedPassword".
     * @throws NoSuchAlgorithmException If SHA-256 algorithm is not available.
     */
    public static String hashPassword(String plainPassword) throws NoSuchAlgorithmException {
        // Generate a random salt (for demonstration; real BCrypt generates salt internally)
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);

        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            md.update(salt); // Add salt to the hash
            byte[] hashedPasswordBytes = md.digest(plainPassword.getBytes());

            // Concatenate salt and hash, then Base64 encode for storage
            String encodedSalt = Base64.getEncoder().encodeToString(salt);
            String encodedHash = Base64.getEncoder().encodeToString(hashedPasswordBytes);

            LOGGER.log(Level.INFO, "Password hashed (SHA-256 for demo).");
            return encodedSalt + ":" + encodedHash;
        } catch (NoSuchAlgorithmException e) {
            LOGGER.log(Level.SEVERE, "Hashing algorithm not found: " + ALGORITHM, e);
            throw e;
        }
    }

    /**
     * Verifies a plain text password against a stored hashed password (including salt).
     * This method is for demonstration and DOES NOT provide sufficient security for production passwords.
     *
     * @param plainPassword The plain text password to verify.
     * @param storedHashedPassword The stored hashed password (e.g., "salt:hashedPassword").
     * @return true if passwords match, false otherwise.
     * @throws NoSuchAlgorithmException If SHA-256 algorithm is not available.
     */
    public static boolean verifyPassword(String plainPassword, String storedHashedPassword) throws NoSuchAlgorithmException {
        if (storedHashedPassword == null || !storedHashedPassword.contains(":")) {
            LOGGER.log(Level.WARNING, "Stored password hash is null or invalid format.");
            return false;
        }

        String[] parts = storedHashedPassword.split(":");
        if (parts.length != 2) {
            LOGGER.log(Level.WARNING, "Stored password hash format is incorrect.");
            return false;
        }
        String encodedSalt = parts[0];
        String storedHash = parts[1];

        byte[] salt = Base64.getDecoder().decode(encodedSalt);

        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            md.update(salt); // Apply the same salt used during hashing
            byte[] hashedPasswordBytes = md.digest(plainPassword.getBytes());

            String newHashedPassword = Base64.getEncoder().encodeToString(hashedPasswordBytes);

            boolean matches = newHashedPassword.equals(storedHash);
            LOGGER.log(Level.INFO, "Password verification result: {0}", matches);
            return matches;
        } catch (NoSuchAlgorithmException e) {
            LOGGER.log(Level.SEVERE, "Hashing algorithm not found: " + ALGORITHM, e);
            throw e;
        }
    }

    /* // Example using jBCrypt (recommended for actual projects)
    // To use jBCrypt, add this dependency to your pom.xml:
    // <dependency>
    //     <groupId>org.mindrot</groupId>
    //     <artifactId>jbcrypt</artifactId>
    //     <version>0.4</version> // Or the latest version
    // </dependency>

    // public static String hashPasswordBCrypt(String plainPassword) {
    //     return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    // }

    // public static boolean verifyPasswordBCrypt(String plainPassword, String hashed) {
    //     return BCrypt.checkpw(plainPassword, hashed);
    // }
    */

    public static void main(String[] args) {
        // --- Demonstration of the SHA-256 utility (NOT SECURE FOR PRODUCTION) ---
        try {
            String plainTextPassword = "MySecretPassword123!";
            String hashedPassword = hashPassword(plainTextPassword);
            System.out.println("Plain Password: " + plainTextPassword);
            System.out.println("Hashed Password (SHA-256 for demo): " + hashedPassword);

            // Verify correct password
            boolean isCorrect = verifyPassword(plainTextPassword, hashedPassword);
            System.out.println("Verification with correct password: " + isCorrect); // Should be true

            // Verify incorrect password
            boolean isIncorrect = verifyPassword("WrongPassword", hashedPassword);
            System.out.println("Verification with incorrect password: " + isIncorrect); // Should be false

            // --- Un-comment the BCrypt example if you add jBCrypt dependency ---
            // System.out.println("\n--- jBCrypt Example (Recommended for Production) ---");
            // String plainTextPasswordBC = "AnotherStrongPass!@#";
            // String hashedPasswordBC = hashPasswordBCrypt(plainTextPasswordBC);
            // System.out.println("Plain Password (BCrypt): " + plainTextPasswordBC);
            // System.out.println("Hashed Password (BCrypt): " + hashedPasswordBC);
            //
            // boolean isCorrectBC = verifyPasswordBCrypt(plainTextPasswordBC, hashedPasswordBC);
            // System.out.println("Verification with correct password (BCrypt): " + isCorrectBC);
            //
            // boolean isIncorrectBC = verifyPasswordBCrypt("WrongPasswordBC", hashedPasswordBC);
            // System.out.println("Verification with incorrect password (BCrypt): " + isIncorrectBC);

        } catch (NoSuchAlgorithmException e) {
            System.err.println("Error: Hashing algorithm not available. " + e.getMessage());
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
        }
    }
}