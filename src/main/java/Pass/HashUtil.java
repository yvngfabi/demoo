package Pass;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class for generating SHA-256 hashes
 */
public class HashUtil {

    /**
     * Generates a SHA-256 hash from a string input
     *
     * @param input The string to hash
     * @return The SHA-256 hash as a hexadecimal string
     * @throws RuntimeException if SHA-256 algorithm is not available
     */
    public static String generateSHA256(String input) {
        try {
            // Get instance of SHA-256 message digest
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Get the hash bytes
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));

            // Convert bytes to hexadecimal string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to generate SHA-256 hash: " + e.getMessage(), e);
        }
    }

    /**
     * Verifies if an input string matches a stored hash
     *
     * @param input The input string to verify
     * @param storedHash The stored hash to compare against
     * @return true if the input matches the stored hash, false otherwise
     */
    public static boolean verifySHA256(String input, String storedHash) {
        String generatedHash = generateSHA256(input);
        return generatedHash.equals(storedHash);
    }

    /**
     * Simple test method to demonstrate usage
     */
    public static void main(String[] args) {
        // Example usage
        String password = "pass123";
        String hashedPassword = generateSHA256(password);

        System.out.println("Original: " + password);
        System.out.println("SHA-256 hash: " + hashedPassword);
        System.out.println("Verification: " + verifySHA256(password, hashedPassword));
    }
}