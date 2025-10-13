package org.example;

import java.io.PrintWriter;
import java.util.Scanner;

public class Library {
    private Catalogue catalogue;
    private UserManager userManager;

    //MAIN FUNCTION
    public static void main(String[] args) {
        System.out.println("---- Library Management System ----");

        Library library = new Library();
        library.setUpLibrary();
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
        return null;
    }

    public User attemptAuthentication(Scanner input, PrintWriter output) {
        return null;
    }

}