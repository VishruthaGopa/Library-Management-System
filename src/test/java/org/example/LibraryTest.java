package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Scanner;


public class LibraryTest {

    // RESP-01
    @Test
    @DisplayName("RESP-01: Check library catalogue size is 20")
    void RESP_01_test_01(){
        InitializeLibrary library = new InitializeLibrary();
        Catalogue catalogue = library.initializeLibrary();

        int size = catalogue.getCatalogueSize();

        assertEquals(20, size);
    }

    @Test
    @DisplayName("RESP-01: Check library catalogue for valid book numbers 1, 10 and 20 for correct titles and authors.")
    void RESP_01_test_02(){

        InitializeLibrary library = new InitializeLibrary();
        Catalogue catalogue = library.initializeLibrary();

        // Test first book (index 0)
        Book firstBook = catalogue.getBook(0);
        assertEquals("Great Gatsby", firstBook.getTitle());
        assertEquals("F. Scott Fitzgerald", firstBook.getAuthor());

        // Test tenth book (index 9)
        Book tenthBook = catalogue.getBook(9);
        assertEquals("The Hobbit", tenthBook.getTitle());
        assertEquals("J.R.R. Tolkien", tenthBook.getAuthor());

        // Test twentieth book (index 19)
        Book twentiethBook = catalogue.getBook(19);
        assertEquals("1984", twentiethBook.getTitle());
        assertEquals("George Orwell", twentiethBook.getAuthor());
    }

    @Test
    @DisplayName("RESP-01: Check if all books initially have 'Available' status")
    void RESP_01_test_3() {
        InitializeLibrary libraryInitializer = new InitializeLibrary();
        Catalogue catalogue = libraryInitializer.initializeLibrary();

        for (int i = 0; i < catalogue.getCatalogueSize(); i++) {
            Book book = catalogue.getBook(i);
            assertEquals("Available", book.getStatus());
        }
    }


    // RESP-02
    @Test
    @DisplayName("RESP-02: Check system initializes exactly 3 user accounts")
    void RESP_02_test_1() {
        UserManager userManager = new UserManager();
        userManager.initializeUsers();

        int userCount = userManager.getUserCount();
        assertEquals(3, userCount);
    }

    @Test
    @DisplayName("RESP-02: Check all users have 0 borrowed books initially")
    void RESP_02_test_2() {
        UserManager userManager = new UserManager();
        userManager.initializeUsers();

        // Test that all 3 users have 0 borrowed books
        for (int i = 0; i < 3; i++) {
            User user = userManager.getUser(i);
            int borrowedCount = user.getBorrowedBooksCount();
            assertEquals(0, borrowedCount);
        }
    }

    @Test
    @DisplayName("RESP-02: Check user accounts have valid usernames and passwords")
    void RESP_02_test_3() {
        UserManager userManager = new UserManager();
        userManager.initializeUsers();

        // Make sure that usernames and passwords are not null or empty
        for (int i = 0; i < 3; i++) {
            User user = userManager.getUser(i);
            assertNotNull(user.getUsername());
            assertFalse(user.getUsername().isEmpty(), "Username should not be empty");
            assertNotNull(user.getPassword());
            assertFalse(user.getPassword().isEmpty(), "Password should not be empty");
        }
    }

    // RESP-03
    @Test
    @DisplayName("RESP-03: Login prompt requests username and password")
    void RESP_03_test_1() {
        StringWriter output = new StringWriter();
        Library library = new Library();
        library.setUpLibrary();

        Scanner input = new Scanner("testPrompt\ntest\n"); // empty input
        library.attemptAuthentication(input, new PrintWriter(output));

        String outputText = output.toString();
        assertTrue(outputText.contains("Username:"), "Should prompt for username");
        assertTrue(outputText.contains("Password:"), "Should prompt for password");
    }

    @Test
    @DisplayName("RESP-03: Display success message and return user object when credentials are valid")
    void RESP_03_test_2() {
        StringWriter output = new StringWriter();
        Library library = new Library();
        library.setUpLibrary();

        Scanner input = new Scanner("vish\nvish123\n");
        User authenticatedUser = library.attemptAuthentication(input, new PrintWriter(output));
        String outputText = output.toString();

        assertNotNull(authenticatedUser);
        assertEquals("vish", authenticatedUser.getUsername());
        assertTrue(outputText.contains("Login successful"));
    }

    @Test
    @DisplayName("RESP-03: Prompts for retry when credentials are invalid")
    void RESP_03_test_3() {
        StringWriter output = new StringWriter();
        PrintWriter writer = new PrintWriter(output);

        Library library = new Library();
        library.setUpLibrary();

        Scanner input = new Scanner(
                "bob\nwrongpassword\n" +  // first attempt (fail)
                "vish\nvish123\n"    // second attempt (success)
        );

        // Call authenticateUser which retries until login is successful
        User authenticatedUser = library.authenticateUser(input, writer);
        String outputText = output.toString();

        // Check that the user is eventually authenticated
        assertNotNull(authenticatedUser);
        assertEquals("vish", authenticatedUser.getUsername());

        // Check that username/password prompts is displayed 2 times
        int usernamePromptCount = outputText.split("Username:").length - 1;
        int passwordPromptCount = outputText.split("Password:").length - 1;
        assertEquals(2, usernamePromptCount);
        assertEquals(2, passwordPromptCount);
    }

    // RESP-04
    @Test
    @DisplayName("RESP-04: Display user menu options after starting user session")
    void RESP_04_test_1() {
        StringWriter output = new StringWriter();
        PrintWriter writer = new PrintWriter(output);
        Library library = new Library();
        library.setUpLibrary();

        UserManager userManager = new UserManager();
        userManager.initializeUsers();
        User testUser = userManager.getUser(2); // Get third user
        Scanner input = new Scanner("3");

        // Start user session which displays the menu
        library.startUserSession(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertNotNull(library.getCurrentUser());
        assertEquals("bob", library.getCurrentUser().getUsername());

        assertTrue(outputText.contains("Borrow a book"));
        assertTrue(outputText.contains("Return a book"));
        assertTrue(outputText.contains("Logout"));
        assertTrue(outputText.contains("Choose an option"));
    }

    @Test
    @DisplayName("RESP-04: Rejects invalid menu selections and prompts user again")
    void RESP_04_test_2() {
        StringWriter output = new StringWriter();
        PrintWriter writer = new PrintWriter(output);
        Library library = new Library();
        library.setUpLibrary();

        UserManager userManager = new UserManager();
        userManager.initializeUsers();
        User testUser = userManager.getUser(2);

        // Test invalid input first followed by valid input (logout)
        Scanner input = new Scanner("invalid\n3\n");

        library.startUserSession(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("Invalid option. Please choose 1, 2, or 3."));
    }



}