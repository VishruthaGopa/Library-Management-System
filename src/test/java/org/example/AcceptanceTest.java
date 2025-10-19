package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Scanner;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AcceptanceTest {

    @Test
    @DisplayName("A-TEST-01: Multi-User Borrow and Return with Availability Validated")
    void A_TEST_01() {
        //ARRANGE
        Library library = new Library();
        library.setUpLibrary();

        Catalogue catalogue = library.getCatalogue();

        UserManager userManager = library.getUserManager();
        User user1 = userManager.getUser(1); // Get user "vish"
        User user2 = userManager.getUser(2); // Get user "bob"

        StringWriter output = new StringWriter();
        PrintWriter writer = new PrintWriter(output);

        // UC-01: USER AUTHENTICATION - User1 login
        String input1 = "vish\nvish123\n";
        Scanner scanner1 = new Scanner(input1);
        User loggedInUser1 = library.authenticateUser(scanner1, writer);
        assertEquals(user1, loggedInUser1);
        assertTrue(output.toString().contains("Login successful! Welcome, vish"));
        assertEquals(user1, library.getCurrentUser());

        // UC-02: BOOK BORROWING - User1 borrows book 1 : Great Gatsby
        String input2 = "1\nyes\n";
        Scanner scanner2 = new Scanner(input2);
        output.getBuffer().setLength(0); // reset
        boolean borrowResult = library.processBookSelectionAndConfirmation(user1, scanner2, writer);
        assertTrue(borrowResult);
        assertTrue(output.toString().contains("Book borrowed successfully!"));

        // Verify book 1 is checked out by user1
        Book book1 = catalogue.getBook(0);
        assertEquals("Checked Out", book1.getStatus());
        assertEquals("Great Gatsby", book1.getTitle());
        assertEquals(user1, book1.getCurrentBorrower());

        // Verify due date calculation and display
        String expectedDueDate = LocalDate.now().plusDays(14).toString();
        assertEquals(expectedDueDate, book1.getDueDate(), "Book due date should be 14 days from today");
        assertTrue(output.toString().contains("Due date: " + expectedDueDate));


        // UC-04: USER LOGOUT - User 1 logs out
        output.getBuffer().setLength(0); // reset
        library.logoutUser(writer);
        assertNull(library.getCurrentUser(), "User should be logged out");
        assertTrue(output.toString().contains("logged out successfully"));

        // UC-01: USER AUTHENTICATION - User2 login
        String input3 = "bob\nbob123\n";
        Scanner scanner3 = new Scanner(input3);
        output.getBuffer().setLength(0); // reset
        User loggedInUser2 = library.authenticateUser(scanner3, writer);
        assertEquals(user2, loggedInUser2);
        assertTrue(output.toString().contains("Login successful! Welcome, bob"));
        assertEquals(user2, library.getCurrentUser());

        // UC-02: BOOK UNAVAILABILITY HANDLING - User2 tries to borrow "Checked Out" book
        // System offers placing hold and user2 rejects
        String input4 = "1\nno";
        Scanner scanner4 = new Scanner(input4);
        output.getBuffer().setLength(0); // reset
        boolean borrowResult2 = library.processBookSelectionAndConfirmation(user2, scanner4, writer);
        assertFalse(borrowResult2);
        assertTrue(output.toString().contains("This book is currently unavailable"));
        assertTrue(output.toString().contains("Would you like to place a hold?"));
        assertTrue(output.toString().contains("No hold placed"));

        // UC-04: USER LOGOUT - User2 logs out
        output.getBuffer().setLength(0); // reset
        library.logoutUser(writer);
        assertNull(library.getCurrentUser(), "User should be logged out");
        assertTrue(output.toString().contains("logged out successfully"));

        // UC-01: USER AUTHENTICATION - User1 logins again
        String input6 = "vish\nvish123\n";
        Scanner scanner6 = new Scanner(input6);
        output.getBuffer().setLength(0); // reset
        User loggedInUser1Again = library.authenticateUser(scanner6, writer);
        assertEquals(user1, loggedInUser1Again);
        assertTrue(output.toString().contains("Login successful! Welcome, vish"));
        assertEquals(user1, library.getCurrentUser());


        // UC-03: BOOK RETURN PROCESS - User1 returns borrowed book
        // Step 1: Display borrowed books list
        output.getBuffer().setLength(0); // reset
        boolean hasBooks = library.displayBorrowedBooks(user1, writer);
        String displayOutput = output.toString();
        assertTrue(hasBooks);
        assertTrue(output.toString().contains("Select a book to return:"));
        assertTrue(displayOutput.contains(book1.getTitle()));
        assertTrue(displayOutput.contains(book1.getAuthor()));
        assertTrue(displayOutput.contains(book1.getDueDate()));


        // Step 2: Select book to return
        String input7 = "1\n";
        Scanner scanner7 = new Scanner(input7);
        output.getBuffer().setLength(0); // reset
        boolean selectResult = library.selectBookToReturn(scanner7, writer); // checks if valid book selection
        assertTrue(selectResult);

        // Step 3: Process the return transaction
        output.getBuffer().setLength(0); // reset
        boolean returnResult = library.processBookReturn(book1, scanner7, writer);
        assertTrue(returnResult);
        assertTrue(output.toString().contains("Book returned successfully"));

        // Verify book status changed to Available
        assertEquals("Available", book1.getStatus());
        assertNull(book1.getCurrentBorrower());

        // UC-04: USER LOGOUT - User1 logs out
        output.getBuffer().setLength(0); // reset
        library.logoutUser(writer);
        assertNull(library.getCurrentUser(), "User should be logged out");
        assertTrue(output.toString().contains("logged out successfully"));

        // UC-01: USER AUTHENTICATION - User2 logins again
        String input8 = "bob\nbob123\n";
        Scanner scanner8 = new Scanner(input8);
        output.getBuffer().setLength(0); // reset
        User loggedInUser2Again = library.authenticateUser(scanner8, writer);
        assertEquals(user2, loggedInUser2Again);
        assertEquals(user2, library.getCurrentUser());

        // UC-02: SUCCESSFUL BORROWING AFTER AVAILABILITY - User2 borrows now available book
        String input9 = "1\nyes\n";
        Scanner scanner9 = new Scanner(input9);
        output.getBuffer().setLength(0); // reset
        output.getBuffer().setLength(0); // reset
        boolean borrowResult3 = library.processBookSelectionAndConfirmation(user2, scanner9, writer);
        assertTrue(borrowResult3);
        assertTrue(output.toString().contains("Book borrowed successfully!"));

        // Verify book 1 is now checked out by user2
        assertEquals("Checked Out", book1.getStatus());
        assertEquals(user2, book1.getCurrentBorrower());
        assertFalse(book1.hasHolds()); // Hold queue should be empty
        output.getBuffer().setLength(0);

        // UC-04: USER LOGOUT - User2 logs out
        output.getBuffer().setLength(0); // reset
        library.logoutUser(writer);
        assertNull(library.getCurrentUser(), "User should be logged out");
        assertTrue(output.toString().contains("logged out successfully"));
    }
}
