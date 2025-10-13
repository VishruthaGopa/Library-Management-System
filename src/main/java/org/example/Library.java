package org.example;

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

        // Print all users
        for (int i = 0; i < userManager.getUserCount(); i++) {
            User user = userManager.getUser(i);
            System.out.println("User " + (i+1) + ": " + user.getUsername() + " (Borrowed books: " + user.getBorrowedBooksCount() + ")");
        }
    }
}