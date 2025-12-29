package auth;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import storage.UserStorage;

/**
 * UserAuthentication class handles user registration and login functionality.
 * Uses PBKDF2 for secure password hashing with salt to protect against rainbow table attacks.
 * Passwords are never stored in plaintext.
 */
public class UserAuthentication {
    // PBKDF2 parameters for password hashing
    private static final int ITERATIONS = 10000; // Number of iterations for key derivation
    private static final int KEY_LENGTH = 256;   // Length of derived key in bits

    /**
     * Hashes a password using PBKDF2 with the provided salt.
     * @param password the plaintext password to hash
     * @param salt the salt bytes for key derivation
     * @return Base64-encoded hash of the password
     * @throws Exception if key derivation fails
     */
    public static String hashPassword(String password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] hash = factory.generateSecret(spec).getEncoded();
        return Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Generates a cryptographically secure random salt.
     * @return 16-byte salt array
     */
    public static byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return salt;
    }

    /**
     * Registers a new user with the given username and password.
     * Hashes the password with a generated salt and stores the credentials.
     * @param username the desired username
     * @param password the plaintext password
     * @return true if registration successful, false if username already exists
     * @throws Exception if hashing or storage fails
     */
    public static boolean register(String username, String password) throws Exception {
        Map<String, String[]> users = UserStorage.loadUsers();
        if (users.containsKey(username)) {
            return false; // user already exists
        }
        byte[] salt = generateSalt();
        String hashedPassword = hashPassword(password, salt);
        String saltStr = Base64.getEncoder().encodeToString(salt);
        UserStorage.saveUser(username, hashedPassword, saltStr);
        return true;
    }

    /**
     * Authenticates a user by verifying the provided password against the stored hash.
     * @param username the username to authenticate
     * @param password the plaintext password to verify
     * @return true if authentication successful, false otherwise
     * @throws Exception if loading users or hashing fails
     */
    public static boolean login(String username, String password) throws Exception {
        Map<String, String[]> users = UserStorage.loadUsers();
        if (!users.containsKey(username)) {
            return false;
        }
        String[] data = users.get(username);
        String storedHash = data[0];
        byte[] salt = Base64.getDecoder().decode(data[1]);
        String computedHash = hashPassword(password, salt);
        return storedHash.equals(computedHash);
    }
}