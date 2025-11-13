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
        LibrarySystem library = new LibrarySystem();
        library.setUpLibrary();

        Catalogue catalogue = library.getCatalogue();

        UserManager userManager = library.getUserManager();
        User user1 = userManager.getUser(0); // Get user "alice"
        User user2 = userManager.getUser(1); // Get user "bob"

        StringWriter output = new StringWriter();
        PrintWriter writer = new PrintWriter(output);

        // UC-01: USER AUTHENTICATION - User1 login
        String input1 = "alice\npass123\n";
        Scanner scanner1 = new Scanner(input1);
        User loggedInUser1 = library.authenticateUser(scanner1, writer);
        assertEquals(user1, loggedInUser1);
        assertTrue(output.toString().contains("Login successful! Welcome, alice"));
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
        assertEquals("The Great Gatsby", book1.getTitle());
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
        String input3 = "bob\npass456\n";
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
        String input6 = "alice\npass123\n";
        Scanner scanner6 = new Scanner(input6);
        output.getBuffer().setLength(0); // reset
        User loggedInUser1Again = library.authenticateUser(scanner6, writer);
        assertEquals(user1, loggedInUser1Again);
        assertTrue(output.toString().contains("Login successful! Welcome, alice"));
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
        boolean returnResult = library.processBookReturn(book1, writer);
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
        String input8 = "bob\npass456\n";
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

    @Test
    @DisplayName("A-TEST-02: Initialization and Authentication with Error Handling")
    void A_TEST_02() {
        // UC-01

        // ARRANGE
        LibrarySystem library = new LibrarySystem();
        library.setUpLibrary();
        Catalogue catalogue = library.getCatalogue();
        UserManager userManager = library.getUserManager();

        // Verify system starts with 20 books
        assertEquals(20, catalogue.getCatalogueSize(),
                "should initialize with exactly 20 books");

        // Verify system starts with 3 borrower accounts
        assertEquals(3, userManager.getUserCount(),
                "should initialize with 3 borrower accounts");

        StringWriter output = new StringWriter();
        PrintWriter writer = new PrintWriter(output);

        // VALID LOGIN - User successfully authenticates
        String validInput1 = "alice\npass123\n";
        Scanner scanner1 = new Scanner(validInput1);
        User validUser = userManager.getUser(0); // "alice"

        User loggedInUser = library.authenticateUser(scanner1, writer);
        String outputAfterValidLogin = output.toString();

        // Verify valid login succeeds
        assertEquals(validUser, loggedInUser);
        assertTrue(outputAfterValidLogin.contains("Login successful! Welcome, alice"));
        assertEquals(validUser, library.getCurrentUser());

        //MENU DISPLAY - Displays available options after login
        StringWriter menuOutput = new StringWriter();
        PrintWriter menuWriter = new PrintWriter(menuOutput);

        library.displayUserMenu(menuWriter);
        String menuText = menuOutput.toString();

        // Verify menu displays all required options and prompts user
        assertTrue(menuText.contains("1. Borrow a book"));
        assertTrue(menuText.contains("2. Return a book"));
        assertTrue(menuText.contains("3. Logout"));
        assertTrue(menuText.contains("Choose an option (1-3):"));

        // LOGOUT - User logs out
        output.getBuffer().setLength(0);//reset the existing output
        library.logoutUser(writer);
        String outputAfterLogout = output.toString();

        assertNull(library.getCurrentUser());
        assertTrue(outputAfterLogout.contains("logged out successfully"));

        // Tested in this order: wrong credentials --> wrong credentials--> correct credentials
        String multipleFailuresInput = "wronguser\nwrongpass\n" +     //First failure
                "invalid\npassword\n" +                                 //Second failure
                "alice\npass123\n";                                      //Final success!
        Scanner scanner2 = new Scanner(multipleFailuresInput);
        StringWriter output2 = new StringWriter();
        PrintWriter writer2 = new PrintWriter(output2);
        User finalUser = library.authenticateUser(scanner2, writer2);
        String loopOutput = output2.toString();
        // Count occurrences to check loop behavior
        int loginPromptCount = countMatches(loopOutput, "Please login to access the library");
        int usernamePromptCount = countMatches(loopOutput, "Username:");
        int passwordPromptCount = countMatches(loopOutput, "Password:");
        int errorMessageCount = countMatches(loopOutput, "Invalid credentials. Please try again.");

        // Verify loop executed multiple times (3 prompts and 2 error messages)
        assertEquals(3, loginPromptCount, "Should show login prompt 3 times");
        assertEquals(3, usernamePromptCount, "Should prompt for username 3 times");
        assertEquals(3, passwordPromptCount, "Should prompt for password 3 times");
        assertEquals(2, errorMessageCount, "Should show error message exactly twice");

        // Verify the loop eventually succeeds
        assertEquals(validUser, finalUser);
        assertTrue(loopOutput.contains("Login successful! Welcome, alice"));
    }

    // Helper to count how many times a string appears in text
    private int countMatches(String outputText, String stringToCount) {
        int count = 0;
        int index = 0;
        while ((index = outputText.indexOf(stringToCount, index)) != -1) {
            count++;
            index += stringToCount.length();
        }
        return count;
    }

}
