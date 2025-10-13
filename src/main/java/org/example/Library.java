package org.example;

public class Library {
    //MAIN FUNCTION
    public static void main(String[] args) {
        System.out.println("---- Library Management System ----");

        // RESP-01: System book collection initialization
        InitializeLibrary libraryInitializer = new InitializeLibrary();
        Catalogue catalogue = libraryInitializer.initializeLibrary();

    }

}