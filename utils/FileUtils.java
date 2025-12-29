package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * FileUtils class provides utility methods for file operations.
 * Handles directory creation, path generation, and file existence checks.
 */
public class FileUtils {

    /**
     * Creates the 'encrypted' directory if it doesn't exist.
     * Used to store encrypted files.
     * @throws IOException if directory creation fails
     */
    public static void createEncryptedDirectory() throws IOException {
        Path dir = Paths.get("encrypted");
        Files.createDirectories(dir);
    }

    /**
     * Generates the encrypted file path for a given original file.
     * Places encrypted files in the 'encrypted/' directory with .enc extension.
     * @param originalFile path to the original file
     * @return path for the encrypted file
     */
    public static String getEncryptedFilePath(String originalFile) {
        Path path = Paths.get(originalFile);
        String fileName = path.getFileName().toString();
        return "encrypted/" + fileName + ".enc";
    }

    /**
     * Checks if a file exists at the given path.
     * @param filePath path to check
     * @return true if file exists, false otherwise
     */
    public static boolean fileExists(String filePath) {
        return Files.exists(Paths.get(filePath));
    }
}