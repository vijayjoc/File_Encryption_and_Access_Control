package crypto;

import java.security.SecureRandom;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * KeyDerivation class handles secure key derivation from passwords using PBKDF2.
 * Generates AES-compatible keys for file encryption/decryption.
 */
public class KeyDerivation {
    // PBKDF2 parameters for key derivation
    private static final int ITERATIONS = 10000; // Number of iterations
    private static final int KEY_LENGTH = 256;   // Key length in bits (256 for AES-256)

    /**
     * Derives an AES encryption key from a password and salt using PBKDF2.
     * @param password the password to derive key from
     * @param salt the salt bytes for key derivation
     * @return AES SecretKey for encryption/decryption
     * @throws Exception if key derivation fails
     */
    public static SecretKey deriveKey(String password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }

    /**
     * Generates a cryptographically secure random salt for key derivation.
     * @return 16-byte salt array
     */
    public static byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return salt;
    }
}