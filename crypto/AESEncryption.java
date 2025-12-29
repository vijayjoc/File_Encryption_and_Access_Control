package crypto;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;

/**
 * AESEncryption class provides AES file encryption and decryption functionality.
 * Uses AES/CBC/PKCS5Padding with PBKDF2-derived keys and random IVs.
 * Encrypted files include salt and IV for secure decryption.
 */
public class AESEncryption {

    /**
     * Encrypts a file using AES/CBC with a key derived from the password.
     * Generates random salt and IV, stores them with the encrypted data.
     * @param inputFile path to the file to encrypt
     * @param outputFile path where encrypted file will be saved
     * @param password password for key derivation
     * @throws Exception if encryption fails
     */
    public static void encryptFile(String inputFile, String outputFile, String password) throws Exception {
        byte[] salt = KeyDerivation.generateSalt();
        SecretKey key = KeyDerivation.deriveKey(password, salt);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding", "SunJCE");
        byte[] iv = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);
        byte[] fileData = Files.readAllBytes(Paths.get(inputFile));
        byte[] encrypted = cipher.doFinal(fileData);
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            fos.write(salt.length);
            fos.write(salt);
            fos.write(iv.length);
            fos.write(iv);
            fos.write(encrypted);
        }
    }

    /**
     * Decrypts a file encrypted with encryptFile method.
     * Reads salt and IV from the encrypted file, derives key from password.
     * @param inputFile path to the encrypted file
     * @param outputFile path where decrypted file will be saved
     * @param password password for key derivation (must match encryption password)
     * @throws Exception if decryption fails or password is incorrect
     */
    public static void decryptFile(String inputFile, String outputFile, String password) throws Exception {
        try (FileInputStream fis = new FileInputStream(inputFile)) {
            int saltLen = fis.read();
            if (saltLen == -1) throw new Exception("Invalid encrypted file");
            byte[] salt = new byte[saltLen];
            fis.read(salt);
            int ivLen = fis.read();
            if (ivLen == -1) throw new Exception("Invalid encrypted file");
            byte[] iv = new byte[ivLen];
            fis.read(iv);
            byte[] encrypted = fis.readAllBytes();
            SecretKey key = KeyDerivation.deriveKey(password, salt);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding", "SunJCE");
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);
            byte[] decrypted = cipher.doFinal(encrypted);
            Files.write(Paths.get(outputFile), decrypted);
        }
    }
}