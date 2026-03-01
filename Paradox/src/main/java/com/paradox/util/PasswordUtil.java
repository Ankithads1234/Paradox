package com.paradox.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final int PBKDF2_ITERATIONS = 100_000;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH = 256;
    private static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String DELIMITER = ":";

    /**
     * Hash a password using PBKDF2 with a random salt.
     * Output format: base64(salt):base64(hash)
     */
    public static String hashPassword(String plainText) {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);

        byte[] hash = pbkdf2Hash(plainText, salt);
        String saltB64 = Base64.getEncoder().encodeToString(salt);
        String hashB64 = Base64.getEncoder().encodeToString(hash);
        return saltB64 + DELIMITER + hashB64;
    }

    /**
     * Verify a plain text password against a stored hash.
     * Supports both new format (salt:hash) and legacy SHA-256 format for migration.
     */
    public static boolean verify(String plainText, String storedHash) {
        if (plainText == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        if (isLegacyHash(storedHash)) {
            return verifyLegacy(plainText, storedHash);
        }
        int idx = storedHash.indexOf(DELIMITER);
        if (idx <= 0 || idx >= storedHash.length() - 1) {
            return false;
        }
        String saltB64 = storedHash.substring(0, idx);
        String hashB64 = storedHash.substring(idx + 1);
        byte[] salt = Base64.getDecoder().decode(saltB64);
        byte[] expectedHash = Base64.getDecoder().decode(hashB64);
        byte[] actualHash = pbkdf2Hash(plainText, salt);
        return java.security.MessageDigest.isEqual(expectedHash, actualHash);
    }

    /**
     * Returns true if the stored hash is in legacy SHA-256 format (no colon).
     */
    public static boolean isLegacyHash(String storedHash) {
        return storedHash != null && !storedHash.contains(DELIMITER);
    }

    private static boolean verifyLegacy(String plainText, String storedHash) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString().equals(storedHash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private static byte[] pbkdf2Hash(String plainText, byte[] salt) {
        try {
            KeySpec spec = new PBEKeySpec(
                    plainText.toCharArray(),
                    salt,
                    PBKDF2_ITERATIONS,
                    KEY_LENGTH
            );
            SecretKeyFactory factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("PBKDF2 hashing failed", e);
        }
    }
}
