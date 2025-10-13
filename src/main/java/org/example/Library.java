package org.example;

public class Library {
    //MAIN FUNCTION
    public static void main(String[] args) {
        System.out.println("---- Library Management System ----");

        // RESP-01: System book collection initialization
        InitializeLibrary libraryInitializer = new InitializeLibrary();
        Catalogue catalogue = libraryInitializer.initializeLibrary();

        // RESP-02: System user accounts initialization
        UserManager userManager = new UserManager();
        userManager.initializeUsers();

        // Print all users
        for (int i = 0; i < userManager.getUserCount(); i++) {
            User user = userManager.getUser(i);
            System.out.println("User " + (i+1) + ": " + user.getUsername() + " (Borrowed books: " + user.getBorrowedBooksCount() + ")");
        }


    }

}