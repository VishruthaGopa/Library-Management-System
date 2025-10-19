package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Scanner;

import java.time.LocalDate;

public class LibraryTest {
    private Library library;
    private UserManager userManager;
    private Catalogue catalogue;

    private StringWriter output;
    private PrintWriter writer;

    @BeforeEach
    void setUp() {
        library = new Library();
        library.setUpLibrary();

        userManager = library.getUserManager();
        catalogue = library.getCatalogue();

        output = new StringWriter();
        writer = new PrintWriter(output);
    }

    // RESP-01
    @Test
    @DisplayName("RESP-01: Check library catalogue size is 20")
    void RESP_01_test_01(){
        int size = catalogue.getCatalogueSize();
        assertEquals(20, size);
    }

    @Test
    @DisplayName("RESP-01: Check library catalogue for valid book numbers 1, 10 and 20 for correct titles and authors.")
    void RESP_01_test_02(){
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
        for (int i = 0; i < catalogue.getCatalogueSize(); i++) {
            Book book = catalogue.getBook(i);
            assertEquals("Available", book.getStatus());
        }
    }


    // RESP-02
    @Test
    @DisplayName("RESP-02: Check system initializes exactly 3 user accounts")
    void RESP_02_test_1() {
        int userCount = userManager.getUserCount();
        assertEquals(3, userCount);
    }

    @Test
    @DisplayName("RESP-02: Check all users have 0 borrowed books initially")
    void RESP_02_test_2() {
        // Test that all 3 users have 0 borrowed books
        for (int i = 0; i < 3; i++) {
            User user = userManager.getUser(i);
            int borrowedCount = user.getBorrowedBooksCount();
            assertEquals(0, borrowedCount);
        }
    }

    @Test
    @DisplayName("RESP-02: Check user accounts have valid usernames")
    void RESP_02_test_3() {
        for (int i = 0; i < 3; i++) {
            User user = userManager.getUser(i);
            assertNotNull(user.getUsername(), "Username should not be null");
            assertFalse(user.getUsername().isEmpty(), "Username should not be empty");
        }
    }

    @Test
    @DisplayName("RESP-02: Check user accounts have valid passwords")
    void RESP_02_test_4() {
        for (int i = 0; i < 3; i++) {
            User user = userManager.getUser(i);
            assertNotNull(user.getPassword(), "Password should not be null");
            assertFalse(user.getPassword().isEmpty(), "Password should not be empty");
        }
    }

    // RESP-03
    @Test
    @DisplayName("RESP-03: Login prompt requests username and password")
    void RESP_03_test_1() {
        Scanner input = new Scanner("testPrompt\ntest\n"); // empty input
        library.attemptAuthentication(input, writer);

        String outputText = output.toString();
        assertTrue(outputText.contains("Username:"), "Should prompt for username");
        assertTrue(outputText.contains("Password:"), "Should prompt for password");
    }

    @Test
    @DisplayName("RESP-03: Return authenticated user object for valid credentials")
    void RESP_03_test_2() {
        Scanner input = new Scanner("vish\nvish123\n");
        User authenticatedUser = library.attemptAuthentication(input, writer);

        assertEquals("vish", authenticatedUser.getUsername());
    }

    @Test
    @DisplayName("RESP-03: Prompts for retry when credentials are invalid")
    void RESP_03_test_3() {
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

    @Test
    @DisplayName("RESP-03: Display login success message for valid credentials")
    void RESP_03_test_4() {
        Scanner input = new Scanner("vish\nvish123\n");
        library.attemptAuthentication(input, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("Login successful"));
    }

    // RESP-04
    @Test
    @DisplayName("RESP-04: Display user menu options")
    void RESP_04_test_1() {
        User testUser = userManager.getUser(2); // Get third user
        Scanner input = new Scanner("3");

        // Start user session which displays the menu
        library.startUserSession(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("Borrow a book"));
        assertTrue(outputText.contains("Return a book"));
        assertTrue(outputText.contains("Logout"));
        assertTrue(outputText.contains("Choose an option"));
    }

    @Test
    @DisplayName("RESP-04: Rejects invalid menu selections and prompts user again")
    void RESP_04_test_2() {
        User testUser = userManager.getUser(2);

        // Test invalid input first followed by valid input (logout)
        Scanner input = new Scanner("invalid\n3\n");

        library.startUserSession(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("Invalid option. Please choose 1, 2, or 3."));
    }

    // RESP-05
    @Test
    @DisplayName("RESP-05: Display borrower's current book count when user has 0 books")
    void RESP_05_test_1() {
        User testUser = userManager.getUser(0); // should have 0 books initially

        library.displayUserBookCount(testUser, writer);
        writer.flush();

        String outputText = output.toString();
        assertTrue(outputText.contains("You currently have 0 books borrowed."));
    }

    @Test
    @DisplayName("RESP-05: Display borrower's current book count when user has 2 books")
    void RESP_05_test_2() {
        User testUser = userManager.getUser(1);

        // User borrows 2 books from the catalogue
        Book book1 = catalogue.getBook(0);
        Book book2 = catalogue.getBook(1);

        testUser.borrowBook(book1);
        testUser.borrowBook(book2);

        library.displayUserBookCount(testUser, writer);
        writer.flush();

        String outputText = output.toString();
        assertTrue(outputText.contains("You currently have 2 books borrowed."));
    }

    // RESP-06
    @Test
    @DisplayName("RESP-06: Catalogue displays all 20 books")
    void RESP_06_test_1() {
        library.displayFullCatalogue(writer);
        writer.flush();
        String outputText = output.toString();

        //should be 20 lines for books
        long count = outputText.lines().filter(line -> line.matches("\\s*\\d+\\s+\\|.*")).count();
        assertEquals(20, count);
    }

    @Test
    @DisplayName("RESP-06: Display all books with title, author, and status")
    void RESP_06_test_2() {
        library.displayFullCatalogue(writer);
        writer.flush();

        String outputText = output.toString();

        String[] lines = outputText.split("\n");
        String firstBookLine = null;
        for (String line : lines) {
            if (line.startsWith("1 ")) { //which starts with ID of 1
                firstBookLine = line.trim();
                break;
            }
        }

        // Check that it contains correct info
        Book firstBook = library.getCatalogue().getBook(0);
        assertTrue(firstBookLine.contains(firstBook.getTitle()));
        assertTrue(firstBookLine.contains(firstBook.getAuthor()));
        assertTrue(firstBookLine.contains(firstBook.getStatus()));
    }

    @Test
    @DisplayName("RESP-06: Catalogue shows checked out status with due date when applicable")
    void RESP_06_test_3() {
        // mark a book as checked out and set a due date
        Book book = catalogue.getBook(0);
        book.setStatus("Checked Out");
        book.setDueDate("2025-10-28");

        library.displayFullCatalogue(writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("Checked Out"));
        assertTrue(outputText.contains("Due: 2025-10-28"));
    }

    // RESP-07
    @Test
    @DisplayName("RESP-07: Process valid book selection and confirmation")
    void RESP_07_test_1() {
        User testUser = userManager.getUser(0);
        Scanner input = new Scanner("10\nyes\n");

        boolean result = library.processBookSelectionAndConfirmation(testUser, input, writer);

        assertTrue(result);
    }

    @Test
    @DisplayName("RESP-07: Return false when user cancels borrowing confirmation")
    void RESP_07_test_2() {
        User testUser = userManager.getUser(0);
        Scanner input = new Scanner("2\nno\n");

        boolean result = library.processBookSelectionAndConfirmation(testUser, input, writer);

        assertFalse(result, "Should return false when user cancels");
    }

    @Test
    @DisplayName("RESP-07: Handle invalid numeric book number selection")
    void RESP_07_test_3() {
        User testUser = userManager.getUser(0);

        Scanner input = new Scanner("23\n"); //invalid book no. (out of range)

        boolean result = library.processBookSelectionAndConfirmation(testUser, input, writer);
        writer.flush();

        assertFalse(result);
    }

    @Test
    @DisplayName("RESP-07: Handle non-numeric book selection")
    void RESP_07_test_4() {
        User testUser = userManager.getUser(0);
        Scanner input = new Scanner("abc\n"); //invalid string

        boolean result = library.processBookSelectionAndConfirmation(testUser, input, writer);
        writer.flush();

        assertFalse(result);
    }

    @Test
    @DisplayName("RESP-07: Display correct book details and confirmation prompts")
    void RESP_07_test_5() {
        User testUser = userManager.getUser(0);
        Scanner input = new Scanner("10\nyes\n");

        library.processBookSelectionAndConfirmation(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("Enter book number to borrow"));
        assertTrue(outputText.contains("Selected Book: The Hobbit by J.R.R. Tolkien"));
        assertTrue(outputText.contains("Confirm borrowing? (yes/no)"));
        assertTrue(outputText.contains("Book borrowed successfully"));
    }

    @Test
    @DisplayName("RESP-07: Display cancellation message when user cancels borrowing")
    void RESP_07_test_6() {
        User testUser = userManager.getUser(0);
        Scanner input = new Scanner("2\nno\n");

        library.processBookSelectionAndConfirmation(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("Selected Book:"));
        assertTrue(outputText.contains("Borrowing cancelled"));
    }

    // RESP-08
    @Test
    @DisplayName("RESP-08: FIFO hold queue works correctly")
    void RESP_08_test_1() {
        User user1 = userManager.getUser(0);
        User user2 = userManager.getUser(1);
        Book book = catalogue.getBook(0);

        //set book as checked out
        book.setStatus("Checked Out");
        book.setCurrentBorrower(userManager.getUser(2));

        // both users place holds
        book.addHold(user1);
        book.addHold(user2);

        assertEquals(2, book.getHoldQueueSize());
        assertEquals(user1, book.getNextHolder());
    }

    @Test
    @DisplayName("RESP-08: Offer hold when book is checked out by another user")
    void RESP_08_test_2() {
        User testUser = userManager.getUser(0);
        User otherUser = userManager.getUser(1);
        Book checkedOutBook = catalogue.getBook(0);

        // mark the book as being checked out by another user
        checkedOutBook.setStatus("Checked Out");
        checkedOutBook.setCurrentBorrower(otherUser);

        Scanner input = new Scanner("1\nyes\n"); //select checked out book and accept hold
        boolean result = library.processBookSelectionAndConfirmation(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertFalse(result);
        assertTrue(outputText.contains("This book is currently unavailable"));
        assertTrue(outputText.contains("Would you like to place a hold?"));
        assertTrue(outputText.contains("Hold placed successfully"));
    }

    @Test
    @DisplayName("RESP-08: User cannot place hold if they already have a hold on the book")
    void RESP_08_test_3() {
        User testUser = userManager.getUser(0);
        Book heldBook = catalogue.getBook(0);

        // Make book current borrower as by a different user
        User otherUser = userManager.getUser(1);
        heldBook.setCurrentBorrower(otherUser);

        // make the user already have a hold on this book
        heldBook.addHold(testUser);

        Scanner input = new Scanner("1\n"); //select book which the user already has hold on
        boolean result = library.processBookSelectionAndConfirmation(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertFalse(result);
        assertTrue(outputText.contains("You already have a hold on this book"));
    }

    @Test
    @DisplayName("RESP-08: User cannot borrow a book they already have checked out")
    void RESP_08_test_4() {
        User testUser = userManager.getUser(0);
        Book ownedBook = catalogue.getBook(0);

        //make user already have this book checked out
        testUser.borrowBook(ownedBook);
        ownedBook.setStatus("Checked Out");
        ownedBook.setCurrentBorrower(testUser);

        Scanner input = new Scanner("1\n"); //select book that user already owns
        boolean result = library.processBookSelectionAndConfirmation(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertFalse(result);
        assertTrue(outputText.contains("You already have this book checked out"));
    }

    @Test
    @DisplayName("RESP-08: Allow hold when user is at borrowing limit but book is available")
    void RESP_08_test_5() {
        User testUser = userManager.getUser(0);

        //user at max borrowing limit of 3 books
        testUser.borrowBook(catalogue.getBook(1));
        testUser.borrowBook(catalogue.getBook(2));
        testUser.borrowBook(catalogue.getBook(3));

        Scanner input = new Scanner("4\nyes\n"); //select available book 4 and accept hold
        boolean result = library.processBookSelectionAndConfirmation(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertFalse(result);
        assertTrue(outputText.contains("3-book borrowing limit"));
        assertTrue(outputText.contains("place a hold"));
        assertTrue(outputText.contains("Hold placed successfully"));
    }

    // RESP-09
    @Test
    @DisplayName("RESP-09: Set current borrower when book is borrowed")
    void RESP_09_test_1() {
        User testUser = userManager.getUser(0);
        Book book = catalogue.getBook(2);

        book.borrowBook(testUser);

        assertEquals(testUser, book.getCurrentBorrower());
    }

    @Test
    @DisplayName("RESP-09: Calculate 14-day due date from a fixed current date and make sure it is YYYY-MM-DD string format")
    void RESP_09_test_2() {
        Book book = catalogue.getBook(2);
        // hardcoded current date
        LocalDate currentDate = LocalDate.of(2025, 10, 10);

        // expected due date string
        String expectedDueDate = "2025-10-24";

        String actualDueDate = book.calculateDueDate(currentDate);
        assertEquals(expectedDueDate, actualDueDate);
    }

    @Test
    @DisplayName("RESP-09: Calculate correct 14-day due date when book is borrowed")
    void RESP_09_test_3() {
        User testUser = userManager.getUser(0);
        Book book = catalogue.getBook(2);

        book.borrowBook(testUser);

        assertEquals(LocalDate.now().plusDays(14).toString(), book.getDueDate());
    }

    // RESP-10
    @Test
    @DisplayName("RESP-10: Book status updates to Checked Out after borrowing")
    void RESP_10_test_1() {
        User testUser = userManager.getUser(0);
        Book book = catalogue.getBook(5);
        book.borrowBook(testUser);

        assertEquals("Checked Out", book.getStatus());
    }

    @Test
    @DisplayName("RESP-10: Book display includes status and due date after borrowing")
    void RESP_10_test_2() {
        User testUser = userManager.getUser(0);
        Book book = catalogue.getBook(5);
        book.borrowBook(testUser);
        library.displayFullCatalogue(writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("Checked Out"));
        assertTrue(outputText.contains("Due:"));
    }


    // RESP-11
    @Test
    @DisplayName("RESP-11: Display borrowing confirmation with due date")
    void RESP_11_test_1() {
        User testUser = userManager.getUser(0);
        Book expectedBook  = catalogue.getBook(11);
        Scanner input = new Scanner("12\nyes\n");

        library.processBookSelectionAndConfirmation(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("Due date:")
                && outputText.contains(expectedBook.getDueDate()));}

    @Test
    @DisplayName("RESP-11: Process borrower completion acknowledgment (press enter to return to menu)")
    void RESP_11_test_2() {
        User testUser = userManager.getUser(0);
        Scanner borrowInput  = new Scanner("12\nyes\n");

        // borrower acknowledging completion
        boolean borrowSuccess = library.processBookSelectionAndConfirmation(testUser, borrowInput, writer);
        if (borrowSuccess) {
            Scanner ackInput = new Scanner("\n");
            library.processCompletionAcknowledgment(ackInput, writer);
        }
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("Press Enter"));
    }

    //RESP-12
    @Test
    @DisplayName("RESP-12: System returns to available functionality after borrowing book")
    void RESP_12_test_1() {
        User testUser = userManager.getUser(0);

        // borrow book (1), and then logout (3)
        Scanner input = new Scanner("1\n12\nyes\n\n3\n");

        library.startUserSession(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        // Count how many times "LIBRARY MENU" appears
        long menuAppearances = outputText.lines()
                .filter(line -> line.contains("LIBRARY MENU"))
                .count();

        assertEquals(2, menuAppearances, "Main Menu should appear exactly twice");
    }

    // RESP-13
    @Test
    @DisplayName("RESP-13: Display borrower's currently borrowed books (with due date)")
    void RESP_13_test_1() {
        User testUser = userManager.getUser(0);
        Book book = catalogue.getBook(5);

        //borrow a book first
        book.borrowBook(testUser);
        testUser.borrowBook(book);

        // display borrowed books
        library.displayBorrowedBooks(testUser, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains(book.getTitle()) && outputText.contains("Due:") && outputText.contains(book.getDueDate()));
    }

    @Test
    @DisplayName("RESP-13: Display message when no books are borrowed")
    void RESP_13_test_2() {
        User testUser = userManager.getUser(0);

        //user has no borrowed books
        library.displayBorrowedBooks(testUser, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("No books currently borrowed"));
    }

    // RESP-14
    @Test
    @DisplayName("RESP-14: Process valid book return selection")
    void RESP_14_test_1() {
        User testUser = userManager.getUser(0);
        Book book = catalogue.getBook(5);

        book.borrowBook(testUser);
        testUser.borrowBook(book);
        library.setCurrentUser(testUser);

        Scanner input = new Scanner("1\n");//select book 1 to return
        boolean result = library.selectBookToReturn(input, writer);
        writer.flush();

        assertTrue(result);
    }

    @Test
    @DisplayName("RESP-14: Handle invalid book number selection (greater than available books)")
    void RESP_14_test_2() {
        User testUser = userManager.getUser(0);
        Book book = catalogue.getBook(5);

        book.borrowBook(testUser);
        testUser.borrowBook(book);
        library.setCurrentUser(testUser);

        Scanner input = new Scanner("2\n"); //invalid selection (only 1 book has been borrowed)
        boolean result = library.selectBookToReturn(input, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(!result && outputText.contains("Invalid selection"));
    }

    @Test
    @DisplayName("RESP-14: Handle invalid book number selection (less than 1)")
    void RESP_14_test_3() {
        User testUser = userManager.getUser(0);
        Book book = catalogue.getBook(5);

        book.borrowBook(testUser);
        testUser.borrowBook(book);
        library.setCurrentUser(testUser);

        Scanner input = new Scanner("0\n"); // selection < 1
        boolean result = library.selectBookToReturn(input, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(!result && outputText.contains("Invalid selection"));
    }

    @Test
    @DisplayName("RESP-14: Handle non-numeric input")
    void RESP_14_test_4() {
        User testUser = userManager.getUser(0);
        Book book = catalogue.getBook(5);
        library.setCurrentUser(testUser);

        book.borrowBook(testUser);
        testUser.borrowBook(book);

        Scanner input = new Scanner("abc\n"); //non-numeric input
        boolean result = library.selectBookToReturn(input, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(!result && outputText.contains("Invalid selection"));
    }

    // RESP-15
    @Test
    @DisplayName("RESP-15: Update book to Available after returning when no holds exist")
    void RESP_15_test_1() {
        User testUser = userManager.getUser(0);
        Book book = catalogue.getBook(5);

        // Borrow book first and then return it
        book.borrowBook(testUser);
        testUser.borrowBook(book);
        library.setCurrentUser(testUser);
        Scanner selectInput = new Scanner("1\n");
        library.selectBookToReturn(selectInput, writer);

        // Get book from the catalogue to test if status is Available
        Book bookToReturn = catalogue.getBook(5);
        library.processBookReturn(bookToReturn, new Scanner(System.in), writer);

        assertEquals("Available", bookToReturn.getStatus());
    }

    @Test
    @DisplayName("RESP-15: Book has no current borrower after returning with no holds")
    void RESP_15_test_2() {
        User testUser = userManager.getUser(0);
        Book book = catalogue.getBook(5);

        // Borrow book first and then return it
        book.borrowBook(testUser);
        testUser.borrowBook(book);
        library.setCurrentUser(testUser);
        Scanner selectInput = new Scanner("1\n");
        library.selectBookToReturn(selectInput, writer);

        // Get book from the catalogue to test if status is Available
        Book bookToReturn = catalogue.getBook(5);
        library.processBookReturn(bookToReturn, new Scanner(System.in), writer);

        assertNull(bookToReturn.getCurrentBorrower());
    }


    @Test
    @DisplayName("RESP-15: Update book to On Hold after returning when holds exist")
    void RESP_15_test_3() {
        User user1 = userManager.getUser(0);
        User user2 = userManager.getUser(1);
        Book book = catalogue.getBook(5);

        // User1 borrows book
        book.borrowBook(user1);
        user1.borrowBook(book);
        library.setCurrentUser(user1);

        // User2 places hold
        book.addHold(user2);

        // then user 1 returns
        library.displayBorrowedBooks(user1, writer);
        Scanner selectInput = new Scanner("1\n");
        library.selectBookToReturn(selectInput, writer);

        library.processBookReturn(book, new Scanner(System.in), writer);

        assertEquals("On Hold", book.getStatus());
    }

    @Test
    @DisplayName("RESP-15: Book has no current borrower after returning with holds (it's not automatically checked out)")
    void RESP_15_test_4() {
        User user1 = userManager.getUser(0);
        User user2 = userManager.getUser(1);
        Book book = catalogue.getBook(5);

        // user1 borrows, user2 places hold
        book.borrowBook(user1);
        user1.borrowBook(book);
        book.addHold(user2);
        library.setCurrentUser(user1);

        // return process
        library.displayBorrowedBooks(user1, writer);
        Scanner selectInput = new Scanner("1\n");
        library.selectBookToReturn(selectInput, writer);
        library.processBookReturn(book, new Scanner(System.in), writer);

        assertNull(book.getCurrentBorrower());
    }

    @Test
    @DisplayName("RESP-15: Next user with hold is notified on login that book is ready to borrow")
    void RESP_15_test_5() {
        User nextUser = userManager.getUser(1);
        Book book = catalogue.getBook(2);

        // book is On Hold with nextUser as next holder (this simulates returns)
        book.setStatus("On Hold");
        book.setCurrentBorrower(null);
        book.addHold(nextUser);

        // NextUser logs in and should see notification
        library.setCurrentUser(nextUser);
        library.checkHoldNotifications(nextUser, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("available for you to borrow"));
        assertTrue(outputText.contains(book.getTitle()));
    }

    // RESP-16
    @Test
    @DisplayName("RESP-16: Display return confirmation message after successful return")
    void RESP_16_test_1() {
        User testUser = userManager.getUser(0);
        Book book = catalogue.getBook(5);

        // Borrow then return book
        book.borrowBook(testUser);
        testUser.borrowBook(book);
        library.setCurrentUser(testUser);

        // 2->return, 1->select 1st book to return, \n->enter acknowledgment, 3->logout
        Scanner input = new Scanner("2\n1\n\n3\n");
        library.startUserSession(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("Book returned successfully"));
        assertTrue(outputText.contains("Press Enter"));
    }

    @Test
    @DisplayName("RESP-16: System returns to available functionality after returning book")
    void RESP_16_test_2() {
        User testUser = userManager.getUser(0);
        Book book = catalogue.getBook(5);

        // Borrow then return book
        book.borrowBook(testUser);
        testUser.borrowBook(book);
        library.setCurrentUser(testUser);

        // 2->return, 1->select 1st book to return, \n->enter acknowledgment, 3->logout
        Scanner input = new Scanner("2\n1\n\n3\n");
        library.startUserSession(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        // Count how many times "LIBRARY MENU" appears
        long menuAppearances = outputText.lines()
                .filter(line -> line.contains("LIBRARY MENU"))
                .count();

        assertEquals(2, menuAppearances, "Main Menu should appear exactly twice");
    }

    // RESP-17
    @Test
    @DisplayName("RESP-17: Display logout confirmation message")
    void RESP_17_test_1() {
        User testUser = userManager.getUser(0);

        Scanner input = new Scanner("3");
        library.startUserSession(testUser, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("logged out successfully"));
    }

    @Test
    @DisplayName("RESP-17: Clear current user session after logout")
    void RESP_17_test_2() {
        User testUser = userManager.getUser(0);

        Scanner input = new Scanner("3");
        library.startUserSession(testUser, input, writer);

        assertNull(library.getCurrentUser());
    }

    // RESP-18
    @Test
    @DisplayName("RESP-18: System returns to authentication after session ends")
    void RESP_18_test_1() {
        Library library = new Library();
        library.setUpLibrary();
        // login -> logout -> "no" to exit
        Scanner input = new Scanner("vish\nvish123\n3\nno\n");

        Library.runLibrarySystem(library, input, writer);
        writer.flush();
        String outputText = output.toString();

        assertTrue(outputText.contains("Would you like to login again"));
    }
}