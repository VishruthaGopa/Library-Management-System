package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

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
}