import auth.UserAuthentication;
import crypto.AESEncryption;
import java.util.Scanner;
import utils.FileUtils;

/**
 * Main class for the File Encryption System.
 * This is the entry point of the application, providing a menu-driven interface
 * for user registration, login, file encryption, and decryption.
 * Only authenticated users can perform encryption/decryption operations.
 */
public class Main {
    // Current logged-in user and their password (stored in memory during session)
    private static String currentUser = null;
    private static String currentPassword = null;

    /**
     * Main method - entry point of the application.
     * Initializes the system, creates necessary directories, and runs the interactive menu loop.
     * Handles user registration, login, file encryption/decryption, and logout.
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            FileUtils.createEncryptedDirectory();
        } catch (Exception e) {
            System.out.println("Error creating encrypted directory: " + e.getMessage());
        }
        System.out.println("File Encryption System");
        boolean exit = false;
        while (!exit) {
            if (currentUser == null) {
                // Not logged in menu
                System.out.println("\nMenu:");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Choose an option (1-3): ");
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
                try {
                    switch (choice) {
                        case 1:
                            System.out.print("Enter username: ");
                            String regUsername = scanner.nextLine();
                            System.out.print("Enter password: ");
                            String regPassword = scanner.nextLine();
                            if (UserAuthentication.register(regUsername, regPassword)) {
                                System.out.println("User registered successfully");
                            } else {
                                System.out.println("User already exists");
                            }
                            break;
                        case 2:
                            System.out.print("Enter username: ");
                            String loginUsername = scanner.nextLine();
                            System.out.print("Enter password: ");
                            String loginPassword = scanner.nextLine();
                            if (UserAuthentication.login(loginUsername, loginPassword)) {
                                currentUser = loginUsername;
                                currentPassword = loginPassword;
                                System.out.println("Logged in as " + currentUser);
                            } else {
                                System.out.println("Invalid credentials");
                            }
                            break;
                        case 3:
                            System.out.println("Exiting...");
                            exit = true;
                            break;
                        default:
                            System.out.println("Invalid option. Please choose 1-3.");
                    }
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            } else {
                // Logged in menu
                System.out.println("\nLogged in as: " + currentUser);
                System.out.println("Menu:");
                System.out.println("1. Encrypt File");
                System.out.println("2. Decrypt File");
                System.out.println("3. Logout");
                System.out.println("4. Exit");
                System.out.print("Choose an option (1-4): ");
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
                try {
                    switch (choice) {
                        case 1:
                            System.out.print("Enter input file path: ");
                            String inputFile = scanner.nextLine();
                            if (!FileUtils.fileExists(inputFile)) {
                                System.out.println("File does not exist");
                                break;
                            }
                            String outputFile = FileUtils.getEncryptedFilePath(inputFile);
                            AESEncryption.encryptFile(inputFile, outputFile, currentPassword);
                            System.out.println("File encrypted to " + outputFile);
                            break;
                        case 2:
                            System.out.print("Enter encrypted file path: ");
                            String encFile = scanner.nextLine();
                            System.out.print("Enter output file path: ");
                            String decFile = scanner.nextLine();
                            if (!FileUtils.fileExists(encFile)) {
                                System.out.println("Encrypted file does not exist");
                                break;
                            }
                            AESEncryption.decryptFile(encFile, decFile, currentPassword);
                            System.out.println("File decrypted to " + decFile);
                            break;
                        case 3:
                            currentUser = null;
                            currentPassword = null;
                            System.out.println("Logged out");
                            break;
                        case 4:
                            System.out.println("Exiting...");
                            exit = true;
                            break;
                        default:
                            System.out.println("Invalid option. Please choose 1-4.");
                    }
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
        scanner.close();
    }
}