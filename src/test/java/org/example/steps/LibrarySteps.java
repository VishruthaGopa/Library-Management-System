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
    }

    @When("user {string} borrows book {string}")
    public void user_borrows_book(String username, String bookTitle) {
        operationResult = library.borrowBook(username, bookTitle);
        operationSuccess = "SUCCESS".equals(operationResult);
    }

    @When("user {string} attempts to borrow book {string}")
    public void user_attempts_to_borrow_book(String username, String bookTitle) {
        operationResult = library.borrowBook(username, bookTitle);
        operationSuccess = "SUCCESS".equals(operationResult);
    }

    @When("user {string} returns book {string}")
    public void user_returns_book(String username, String bookTitle) {
        operationResult = library.returnBook(username, bookTitle);
        operationSuccess = operationResult.startsWith("SUCCESS");
    }

    @When("user {string} logs out")
    public void user_logs_out(String username) {
        library.logoutUser();
    }

    @Then("user {string} is the current borrower of {string}")
    public void user_is_current_borrower_of(String username, String bookTitle) {
        boolean isCheckedOut = library.isBookCheckedOutToUser(bookTitle, username);
        assertTrue(isCheckedOut, "Book " + bookTitle + " should be checked out to " + username);
    }

    @Then("book {string} is available")
    public void book_is_available(String bookTitle) {
        boolean isAvailable = library.isBookAvailable(bookTitle);
        assertTrue(isAvailable, "Book " + bookTitle + " should be available");
    }

    @Then("book {string} is unavailable")
    public void book_is_unavailable(String bookTitle) {
        boolean isAvailable = library.isBookAvailable(bookTitle);
        assertFalse(isAvailable, "Book " + bookTitle + " should be unavailable");
    }

    @Then("user {string} has {int} book(s) borrowed")
    public void user_should_have_books_borrowed(String username, int expectedCount) {
        int actualCount = library.getBorrowedBooksCount(username);
        assertEquals(expectedCount, actualCount, "User " + username + " should have " + expectedCount + " books borrowed");
    }

    @Then("the borrow operation fails due to book being unavailable")
    public void borrow_operation_should_fail_due_to_book_unavailable() {
        assertFalse(operationSuccess, "Borrow operation should fail");
        assertEquals("BOOK_UNAVAILABLE", operationResult,
                "Operation should fail with BOOK_UNAVAILABLE");
    }

    @Then("the borrow operation fails due to user already having a hold")
    public void borrow_operation_fails_due_to_existing_hold() {
        assertFalse(operationSuccess, "Borrow operation should fail");
        assertEquals("ALREADY_HAS_HOLD", operationResult,
                "Operation should fail with ALREADY_HAS_HOLD, but got: " + operationResult);
    }

    @Then("book {string} appears as {string} to user {string}")
    public void book_appears_as_status_to_user(String bookTitle, String expectedStatus, String username) {
        Book book = library.findBookByTitle(bookTitle);
        String actualStatus = library.getDisplayStatusForCurrentUser(book);

        assertTrue(actualStatus.startsWith(expectedStatus),
                "User " + username + " should see that " + bookTitle + " starts with '" + expectedStatus + "', but sees: '" + actualStatus + "'");
    }

    @When("user {string} places a hold on book {string}")
    public void user_places_hold_on_book(String username, String bookTitle) {
        String result = library.placeHold(username, bookTitle);
        assertEquals("SUCCESS", result, "User " + username + " should be able to place hold on " + bookTitle);
    }

    @Then("user {string} has a hold on book {string}")
    public void user_has_hold_on_book(String username, String bookTitle) {
        boolean hasHold = library.userHasHold(bookTitle, username);
        assertTrue(hasHold, "User " + username + " should have a hold on " + bookTitle);
    }

    @Then("user {string} no longer has a hold on book {string}")
    public void user_no_longer_has_hold_on_book(String username, String bookTitle) {
        boolean hasHold = library.userHasHold(bookTitle, username);
        assertFalse(hasHold, "User " + username + " should no longer have a hold on " + bookTitle);
    }

    @Then("the hold queue for {string} has {int} user(s)")
    public void hold_queue_has_users(String bookTitle, int expectedCount) {
        Book book = library.findBookByTitle(bookTitle);
        int holdQueueSize = book.getHoldQueueSize();
        assertEquals(expectedCount, holdQueueSize, "Hold queue for " + bookTitle + " should have " + expectedCount + " users");
    }

    @Then("user {string} has a notification for book {string}")
    public void user_has_notification_for_book(String username, String bookTitle) {
        User user = userManager.findUserByUsername(username);
        boolean hasNotification = library.checkNotificationsForBook(user, bookTitle);
        assertTrue(hasNotification, "User " + username + " should have a notification for " + bookTitle);
    }

    @Then("user {string} does not have a notification for book {string}")
    public void user_does_not_have_notification_for_book(String username, String bookTitle) {
        User user = userManager.findUserByUsername(username);
        boolean hasNotification = library.checkNotificationsForBook(user, bookTitle);
        assertFalse(hasNotification, "User " + username + " should not have a notification for " + bookTitle);
    }

    @Then("user {string} is next in line for book {string}")
    public void user_is_next_in_line_for_book(String username, String bookTitle) {
        Book book = library.findBookByTitle(bookTitle);
        User isNextHolder = book.getNextHolder();
        assertEquals(isNextHolder.getUsername(), username, "User " + username + " should be next in line for " + bookTitle);
    }

    @Then("user {string} is at borrowing limit")
    public void user_is_at_borrowing_limit(String username) {
        boolean atLimit = library.isAtBorrowingLimit(username);
        assertTrue(atLimit, "User " + username + " should be at borrowing limit");
    }

    @Then("user {string} is not at borrowing limit")
    public void user_is_not_at_borrowing_limit(String username) {
        boolean atLimit = library.isAtBorrowingLimit(username);
        assertFalse(atLimit, "User " + username + " should not be at borrowing limit");
    }

    @Then("the borrow operation fails due to borrowing limit")
    public void borrow_operation_fails_due_to_borrowing_limit() {
        assertFalse(operationSuccess, "Borrow operation should fail");
        assertEquals("AT_BORROWING_LIMIT", operationResult,
                "Operation should fail with AT_BORROWING_LIMIT, but got: " + operationResult);
    }

    @When("user {string} attempts to return")
    public void user_attempts_to_return(String username) {
        operationSuccess = library.canProceedWithReturn(username);
    }

    @Then("user {string} cannot proceed with return due to no borrowed books")
    public void user_cannot_proceed_with_return(String username) {
        assertFalse(operationSuccess, "User " + username + " should not be able to proceed with return");
    }

    @Then("all books show as available when none are borrowed")
    public void all_books_show_as_available_when_none_are_borrowed() {
        boolean allAvailable = library.areAllBooksAvailable();
        assertTrue(allAvailable, "All books should show as available when none are borrowed");
    }


    @Then("the hold queue for {string} contains users in order: {string}")
    public void verify_hold_queue_order(String bookTitle, String expectedOrder) {
        Book book = library.findBookByTitle(bookTitle);
        String actualOrder = book.getHoldQueueOrderUsernames();

        assertEquals(expectedOrder, actualOrder,
                "Hold queue order mismatch for " + bookTitle);
    }
}
