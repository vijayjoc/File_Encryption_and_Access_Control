package storage;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * UserStorage class handles persistent storage of user credentials.
 * Stores usernames, hashed passwords, and salts in a text file.
 * Each line format: username hashedPassword salt
 */
public class UserStorage {
    // Path to the file storing user data
    private static final String STORAGE_FILE = "storage/users.txt";

    /**
     * Saves a new user's credentials to the storage file.
     * Appends the user data to the file in the format: username hashedPassword salt
     * @param username the username
     * @param hashedPassword Base64-encoded password hash
     * @param salt Base64-encoded salt
     * @throws IOException if file writing fails
     */
    public static void saveUser(String username, String hashedPassword, String salt) throws IOException {
        Path path = Paths.get(STORAGE_FILE);
        Files.createDirectories(path.getParent());
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(username + " " + hashedPassword + " " + salt);
            writer.newLine();
        }
    }

    /**
     * Loads all user credentials from the storage file.
     * @return Map of username to String array [hashedPassword, salt]
     * @throws IOException if file reading fails
     */
    public static Map<String, String[]> loadUsers() throws IOException {
        Map<String, String[]> users = new HashMap<>();
        Path path = Paths.get(STORAGE_FILE);
        if (!Files.exists(path)) {
            return users;
        }
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(" ");
                if (parts.length == 3) {
                    users.put(parts[0], new String[]{parts[1], parts[2]});
                }
            }
        }
        return users;
    }
}