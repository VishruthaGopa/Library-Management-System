package org.example.steps;

import org.example.LibrarySystem;
import org.example.UserManager;
import org.example.User;
import org.example.Book;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import static org.junit.jupiter.api.Assertions.*;

public class LibrarySteps {
    private LibrarySystem library;
    private UserManager userManager;
    private String operationResult;
    private boolean operationSuccess;

    @Given("the library system is initialized with users and books")
    public void the_library_system_is_initialized_with_users_and_books() {
        library = new LibrarySystem();
        library.setUpLibrary();
        userManager = library.getUserManager();
        System.out.println("Library system initialized with users and books");
    }

    @Given("user {string} logs in")
    public void user_logs_in(String username) {
        // Get the user to find their password
        User user = userManager.findUserByUsername(username);
        assertNotNull(user, "User " + username + " should exist");

        // Use the business logic authentication method
        String password = user.getPassword();
        boolean authSuccess = library.authenticateUser(username, password);
        assertTrue(authSuccess, "User " + username + " should authenticate successfully");

        System.out.println("User " + username + " is logged in");
    }

    @When("user {string} borrows book {string}")
    public void user_borrows_book(String username, String bookTitle) {
        operationResult = library.borrowBook(username, bookTitle);
        operationSuccess = "SUCCESS".equals(operationResult);
        System.out.println("User " + username + " borrows book " + bookTitle + " successfully");
    }

    @When("user {string} attempts to borrow book {string}")
    public void user_attempts_to_borrow_book(String username, String bookTitle) {
        operationResult = library.borrowBook(username, bookTitle);
        operationSuccess = "SUCCESS".equals(operationResult);
        System.out.println("User " + username + " attempts to borrow book " + bookTitle);
    }

    @When("user {string} returns book {string}")
    public void user_returns_book(String username, String bookTitle) {
        operationResult = library.returnBook(username, bookTitle);
        operationSuccess = operationResult.startsWith("SUCCESS");
        System.out.println("User " + username + " returns book " + bookTitle);
    }

    @When("user {string} logs out")
    public void user_logs_out(String username) {
        library.logoutUser();
        System.out.println("User " + username + " logs out");
    }

    @Then("user {string} is the current borrower of {string}")
    public void user_is_current_borrower_of(String username, String bookTitle) {
        boolean isCheckedOut = library.isBookCheckedOutToUser(bookTitle, username);
        assertTrue(isCheckedOut, "Book " + bookTitle + " should be checked out to " + username);
        System.out.println("Book " + bookTitle + " is checked out to user " + username + " - Verified");
    }

    @Then("book {string} is available")
    public void book_is_available(String bookTitle) {
        boolean isAvailable = library.isBookAvailable(bookTitle);
        assertTrue(isAvailable, "Book " + bookTitle + " should be available");
        System.out.println("Book " + bookTitle + " is available - Verified");
    }

    @Then("book {string} should not be available")
    public void book_should_not_be_available(String bookTitle) {
        boolean isAvailable = library.isBookAvailable(bookTitle);
        assertFalse(isAvailable, "Book " + bookTitle + " should not be available");
        System.out.println("Book " + bookTitle + " is not available - Verified");
    }

    @Then("user {string} has {int} book(s) borrowed")
    public void user_should_have_books_borrowed(String username, int expectedCount) {
        int actualCount = library.getBorrowedBooksCount(username);
        assertEquals(expectedCount, actualCount, "User " + username + " should have " + expectedCount + " books borrowed");
        System.out.println("User " + username + " has " + actualCount + " book(s) borrowed - Verified");
    }

    @Then("the borrow operation fails due to book being unavailable")
    public void borrow_operation_should_fail_due_to_book_unavailable() {
        assertFalse(operationSuccess, "Borrow operation should fail");
        assertEquals("BOOK_UNAVAILABLE", operationResult,
                "Operation should fail with BOOK_UNAVAILABLE");
        System.out.println("Borrow operation failed as expected due to book being unavailable - Verified");
    }

    @Then("the borrow operation fails due to user already having a hold")
    public void borrow_operation_fails_due_to_existing_hold() {
        assertFalse(operationSuccess, "Borrow operation should fail");
        assertEquals("ALREADY_HAS_HOLD", operationResult,
                "Operation should fail with ALREADY_HAS_HOLD, but got: " + operationResult);
        System.out.println("Borrow operation failed due to existing hold - Verified");
    }

    @Then("book {string} appears as Available to user {string}")
    public void book_appears_as_available_to_user(String bookTitle, String username) {
        Book book = library.findBookByTitle(bookTitle);

        String displayStatus = library.getDisplayStatusForCurrentUser(book);
        assertEquals("Available", displayStatus, "User " + username + " should see that " + bookTitle + " is available, but sees: " + displayStatus);
        System.out.println("User " + username + " sees that book " + bookTitle + " is available - Verified");
    }

    @Then("book {string} appears as Checked Out to user {string}")
    public void book_appears_as_checked_out_to_user(String bookTitle, String username) {
        Book book = library.findBookByTitle(bookTitle);

        String displayStatus = library.getDisplayStatusForCurrentUser(book);
        boolean isCheckedOut = displayStatus.startsWith("Checked Out");
        assertTrue(isCheckedOut, "User " + username + " should see that " + bookTitle + " is checked out, but sees: " + displayStatus);
        System.out.println("User " + username + " sees that book " + bookTitle + " is checked out - Verified");
    }

    @Then("book {string} appears as On Hold to user {string}")
    public void book_appears_as_on_hold_to_user(String bookTitle, String username) {
        Book book = library.findBookByTitle(bookTitle);

        String displayStatus = library.getDisplayStatusForCurrentUser(book);
        assertEquals("On Hold", displayStatus, "User " + username + " should see that " + bookTitle + " is on hold, but sees: " + displayStatus);
        System.out.println("User " + username + " sees that book " + bookTitle + " is on hold - Verified");
    }




    @When("user {string} places a hold on book {string}")
    public void user_places_hold_on_book(String username, String bookTitle) {
        String result = library.placeHold(username, bookTitle);
        assertEquals("SUCCESS", result, "User " + username + " should be able to place hold on " + bookTitle);
        System.out.println("User " + username + " placed hold on " + bookTitle);
    }

    @Then("user {string} has a hold on book {string}")
    public void user_has_hold_on_book(String username, String bookTitle) {
        boolean hasHold = library.userHasHold(bookTitle, username);
        assertTrue(hasHold, "User " + username + " should have a hold on " + bookTitle);
        System.out.println("User " + username + " has a hold on " + bookTitle + " - Verified");
    }

    @Then("user {string} no longer has a hold on book {string}")
    public void user_no_longer_has_hold_on_book(String username, String bookTitle) {
        boolean hasHold = library.userHasHold(bookTitle, username);
        assertFalse(hasHold, "User " + username + " should no longer have a hold on " + bookTitle);
        System.out.println("User " + username + " no longer has a hold on " + bookTitle + " - Verified");
    }

    @Then("the hold queue for {string} has {int} user(s)")
    public void hold_queue_has_users(String bookTitle, int expectedCount) {
        Book book = library.findBookByTitle(bookTitle);
        int holdQueueSize = book.getHoldQueueSize();
        assertEquals(expectedCount, holdQueueSize, "Hold queue for " + bookTitle + " should have " + expectedCount + " users");
        System.out.println("Hold queue for " + bookTitle + " has " + holdQueueSize + " user(s) - Verified");
    }

    @Then("user {string} has a notification for book {string}")
    public void user_has_notification_for_book(String username, String bookTitle) {
        User user = userManager.findUserByUsername(username);
        boolean hasNotification = library.checkNotificationsForBook(user, bookTitle);
        assertTrue(hasNotification, "User " + username + " should have a notification for " + bookTitle);
        System.out.println("User " + username + " has a notification for " + bookTitle + " - Verified");
    }

    @Then("user {string} does not have a notification for book {string}")
    public void user_does_not_have_notification_for_book(String username, String bookTitle) {
        User user = userManager.findUserByUsername(username);
        boolean hasNotification = library.checkNotificationsForBook(user, bookTitle);
        assertFalse(hasNotification, "User " + username + " should not have a notification for " + bookTitle);
        System.out.println("User " + username + " does not have a notification for " + bookTitle + " - Verified");
    }

    @Then("user {string} is next in line for book {string}")
    public void user_is_next_in_line_for_book(String username, String bookTitle) {
        Book book = library.findBookByTitle(bookTitle);
        User isNextHolder = book.getNextHolder();
        assertEquals(isNextHolder.getUsername(), username, "User " + username + " should be next in line for " + bookTitle);
        System.out.println("User " + username + " is next in line for " + bookTitle + " - Verified");
    }


    @Then("debug hold queue for {string}")
    public void debug_hold_queue_for(String bookTitle) {
        Book book = library.findBookByTitle(bookTitle);
        System.out.println("DEBUG - Book: " + bookTitle);
        System.out.println("DEBUG - Status: " + book.getStatus());
        System.out.println("DEBUG - Current Borrower: " + (book.getCurrentBorrower() != null ? book.getCurrentBorrower().getUsername() : "null"));
        System.out.println("DEBUG - Next Holder: " + (book.getNextHolder() != null ? book.getNextHolder().getUsername() : "null"));
        System.out.println("DEBUG - Hold Queue Size: " + book.getHoldQueueSize());

        System.out.println("checkBookAvailability for bob" + library.checkBookAvailability("bob", bookTitle));
        System.out.println("checkBookAvailability for charlie" + library.checkBookAvailability("charlie", bookTitle));
    }

    @Then("user {string} is at borrowing limit")
    public void user_is_at_borrowing_limit(String username) {
        boolean atLimit = library.isAtBorrowingLimit(username);
        assertTrue(atLimit, "User " + username + " should be at borrowing limit");
        System.out.println("User " + username + " is at borrowing limit - Verified");
    }

    @Then("user {string} is not at borrowing limit")
    public void user_is_not_at_borrowing_limit(String username) {
        boolean atLimit = library.isAtBorrowingLimit(username);
        assertFalse(atLimit, "User " + username + " should not be at borrowing limit");
        System.out.println("User " + username + " is not at borrowing limit - Verified");
    }

    @Then("the borrow operation fails due to borrowing limit")
    public void borrow_operation_fails_due_to_borrowing_limit() {
        assertFalse(operationSuccess, "Borrow operation should fail");
        assertEquals("AT_BORROWING_LIMIT", operationResult,
                "Operation should fail with AT_BORROWING_LIMIT, but got: " + operationResult);
        System.out.println("Borrow operation failed due to borrowing limit - Verified");
    }


//    private int result;
//    private Calculator calculator;
//
//    @Given("I have a calculator")
//    public void i_have_a_calculator() {
//        calculator = new Calculator();
//        System.out.println("Calculator initialized");
//    }
//
//    @When("I add {int} and {int}")
//    public void i_add_and(int num1, int num2) {
//        result = calculator.add(num1, num2);
//        System.out.println("Adding " + num1 + " + " + num2 + " = " + result);
//    }
//
//    @When("I subtract {int} from {int}")
//    public void i_subtract_from(int num2, int num1) {
//        result = calculator.subtract(num1, num2);
//        System.out.println("Subtracting " + num1 + " - " + num2 + " = " + result);
//    }
//
//    @Then("the result should be {int}")
//    public void the_result_should_be(int expected) {
//        assertEquals(expected, result, "Expected result to be " + expected + " but got " + result);
//        System.out.println("Result verified: " + result);
//    }
//
}
