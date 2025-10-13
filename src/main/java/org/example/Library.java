package org.example;

import java.io.PrintWriter;
import java.util.Scanner;

public class Library {
    private Catalogue catalogue;
    private UserManager userManager;
    private User currentUser;

    //MAIN FUNCTION
    public static void main(String[] args) {
        System.out.println("---- Library Management System ----");

        Library library = new Library();
        library.setUpLibrary();

        Scanner input = new Scanner(System.in);
        PrintWriter output = new PrintWriter(System.out, true);

        User user = library.authenticateUser(input, output);

        input.close();

    }

    public void setUpLibrary() {
        // RESP-01: System book collection initialization
        InitializeLibrary libraryInitializer = new InitializeLibrary();
        catalogue = libraryInitializer.initializeLibrary();

        // RESP-02: System user accounts initialization
        userManager = new UserManager();
        userManager.initializeUsers();
    }

    public User authenticateUser(Scanner input, PrintWriter output) {
        User authenticatedUser = null;

        while (authenticatedUser == null) {
            authenticatedUser = attemptAuthentication(input, output);
            if (authenticatedUser == null) {
                output.println("Invalid credentials. Please try again.");
            }
        }

        return authenticatedUser;
    }

    public User attemptAuthentication(Scanner input, PrintWriter output) {
        output.println("Please login to access the library");

        output.print("Username: ");
        output.flush();
        String username = input.nextLine();

        output.print("Password: ");
        output.flush();
        String password = input.nextLine();

        User authenticatedUser = findUserByCredentials(username, password);

        if (authenticatedUser != null) {
            output.println("\nLogin successful! Welcome, " + authenticatedUser.getUsername() + ".");
        }

        return authenticatedUser;
    }

    private User findUserByCredentials(String username, String password) {
        for (int i = 0; i < userManager.getUserCount(); i++) {
            User user = userManager.getUser(i);
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public void startUserSession(User user, Scanner input, PrintWriter output) {
    }

    public User getCurrentUser() {
        return currentUser;
    }



}