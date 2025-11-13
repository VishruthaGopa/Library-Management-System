package org.example;

import java.io.PrintWriter;
import java.util.Scanner;
import java.util.ArrayList;

public class LibrarySystem {
    private Catalogue catalogue;
    private UserManager userManager;
    private User currentUser;
    private Book selectedReturnBook;

    // MAIN FUNCTION
    public static void main(String[] args) {
        System.out.println("---- Library Management System ----");
        LibrarySystem library = new LibrarySystem();
        library.setUpLibrary();
        Scanner input = new Scanner(System.in);
        PrintWriter output = new PrintWriter(System.out, true);

        runLibrarySystem(library, input, output);
        input.close();
    }

    public void setUpLibrary() {
        InitializeLibrary libraryInitializer = new InitializeLibrary();
        catalogue = libraryInitializer.initializeLibrary();
        userManager = new UserManager();
        userManager.initializeUsers();
    }

    // BUSINESS LOGIC: Check book availability for current user (different cases)
    public String checkBookAvailability(String username, String bookTitle) {
        User user = userManager.findUserByUsername(username);
        Book book = findBookByTitle(bookTitle);

        if (user == null) return "USER_NOT_FOUND";
        if (book == null) return "BOOK_NOT_FOUND";

        String status = book.getStatus();

        // Case 1: User already has this book checked out
        if ("Checked Out".equals(status) && user.equals(book.getCurrentBorrower())) {
            return "ALREADY_HAS_BOOK";
        }

        // Case 2: Book is On Hold but user is the next holder -> they can borrow it (if under limit)
        if ("On Hold".equals(status) && book.getCurrentBorrower() == null && user.equals(book.getNextHolder())) {
            if (user.getBorrowedBooksCount() >= 3) {
                return "AT_BORROWING_LIMIT";
            }
            return "CAN_BORROW";
        }
        // Case 3: User already has a hold on this book (but not next in line)
        if (book.hasHold(user)) {
            return "ALREADY_HAS_HOLD";
        }

        // Case 4: Book is unavailable (Checked Out or On Hold for someone else)
        if (("Checked Out".equals(status) || "On Hold".equals(status)) && !book.hasHold(user)) {
            return "BOOK_UNAVAILABLE";
        }

        // Case 5: Book is available but user is at 3-book borrowing limit
        if ("Available".equals(status) && user.getBorrowedBooksCount() >= 3) {
            return "AT_BORROWING_LIMIT";
        }

        // Case 6: Book is available and user is under 3-book borrowing limit -> can borrow
        return "CAN_BORROW";
    }

    // BUSINESS LOGIC: Borrow book
    public String borrowBook(String username, String bookTitle) {
        String availability = checkBookAvailability(username, bookTitle);
        if (!"CAN_BORROW".equals(availability)) {
            return availability;
        }

        User user = userManager.findUserByUsername(username);
        Book book = findBookByTitle(bookTitle);

        user.borrowBook(book);
        book.borrowBook(user);

        // If book was on hold for this user, remove them from hold queue
        if (book.hasHold(user)) {
            book.removeHold(user);
        }
        return "SUCCESS";
    }

    // BUSINESS LOGIC: Place hold
    public String placeHold(String username, String bookTitle) {
        User user = userManager.findUserByUsername(username);
        Book book = findBookByTitle(bookTitle);

        if (user == null) return "USER_NOT_FOUND";
        if (book == null) return "BOOK_NOT_FOUND";

        if (book.hasHold(user)) {
            return "ALREADY_HAS_HOLD";
        }

        book.addHold(user);
        return "SUCCESS";
    }

    // BUSINESS LOGIC: Return book
    public String returnBook(String username, String bookTitle) {
        User user = userManager.findUserByUsername(username);
        Book book = findBookByTitle(bookTitle);

        if (user == null) return "USER_NOT_FOUND";
        if (book == null) return "BOOK_NOT_FOUND";

        if (!user.getBorrowedBooks().contains(book)) {
            return "USER_DOESNT_HAVE_BOOK";
        }

        user.returnBook(book);
        book.setCurrentBorrower(null);
        book.setDueDate(null);

        if (book.hasHolds()) {
            book.setStatus("On Hold");
        } else {
            book.setStatus("Available");
        }
        return "SUCCESS";
    }

    public Book findBookByTitle(String title) {
        for (int i = 0; i < catalogue.getCatalogueSize(); i++) {
            Book book = catalogue.getBook(i);
            if (book.getTitle().equals(title)) {
                return book;
            }
        }
        return null;
    }

    public User findUserByCredentials(String username, String password) {
        for (int i = 0; i < userManager.getUserCount(); i++) {
            User user = userManager.getUser(i);
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    // Getters
    public User getCurrentUser() { return currentUser; }
    public Catalogue getCatalogue() { return catalogue; }
    public UserManager getUserManager() { return userManager; }
    public void setCurrentUser(User user) { this.currentUser = user; }

    // UI: main system loop
    public static void runLibrarySystem(LibrarySystem library, Scanner input, PrintWriter output) {
        boolean systemRunning = true;

        while (systemRunning) {
            User user = library.authenticateUser(input, output);
            if (user != null) {
                library.startUserSession(user, input, output);
            }

            //Ask if another user wants to log in after someone logs out
            output.print("\nWould you like to login again? (yes/no): ");
            output.flush();
            String response = input.nextLine().trim().toLowerCase();

            if (!"yes".equals(response) && !"y".equals(response)) {
                systemRunning = false;
            }
        }
    }

    //UI: Authenticate user with retry loop until valid credentials are given
    public User authenticateUser(Scanner input, PrintWriter output) {
        User authenticatedUser = null;
        while (authenticatedUser == null) {
            authenticatedUser = attemptAuthentication(input, output);
            if (authenticatedUser == null) {
                output.println("Invalid credentials. Please try again.");
            }
        }
        this.currentUser = authenticatedUser;
        return authenticatedUser;
    }

    // UI: Single authentication attempt, prompts and then validates
    public User attemptAuthentication(Scanner input, PrintWriter output) {
        output.println("Please login to access the library");

        output.print("Username: ");
        output.flush();
        String username = input.nextLine();

        output.print("Password: ");
        output.flush();
        String password = input.nextLine();

        boolean authSuccess = authenticateUser(username, password);

        if (authSuccess) {
            User authenticatedUser = getCurrentUser();
            output.println("\nLogin successful! Welcome, " + authenticatedUser.getUsername() + ".");
            return authenticatedUser;
        }

        return null;
    }

    // BUSINESS LOGIC: Authentication
    public boolean authenticateUser(String username, String password) {
        User authenticatedUser = findUserByCredentials(username, password);
        if (authenticatedUser != null) {
            this.currentUser = authenticatedUser;
            return true;
        }
        return false;
    }

    // UI: User session loop
    public void startUserSession(User user, Scanner input, PrintWriter output) {
        boolean sessionActive = true;

        // Check if any books on hold have become available and notify
        checkHoldNotifications(user, output);

        while (sessionActive) {
            displayUserMenu(output);

            String userChoice = input.nextLine();
            output.flush();

            switch (userChoice) {
                case "1":
                    output.println("You selected option 1: Borrow a book");
                    displayUserBookCount(user, output);
                    displayFullCatalogue(output);
                    boolean borrowSuccess = processBookSelectionAndConfirmation(user, input, output);
                    if (borrowSuccess) {
                        processCompletionAcknowledgment(input, output);
                    }
                    break;
                case "2":
                    output.println("You selected option 2: Return a book");
                    if (!canProceedWithReturn(user.getUsername())) {
                        output.println("No books currently borrowed.");
                        output.println("Returning to main menu...");
                        break; //return to menu
                    }
                    // Only proceed if user has books to return
                    boolean hasBooks = displayBorrowedBooks(user, output);
                    boolean returnSelection = selectBookToReturn(input, output);
                    if (!returnSelection) {
                        break;
                    }
                    boolean returnSuccess = processBookReturn(selectedReturnBook, output);
                    if (returnSuccess) {
                        processCompletionAcknowledgment(input, output);
                    }
                    break;
                case "3":
                    output.println("You selected option 3: Logout");
                    logoutUser(output);
                    sessionActive =false;
                    break;
                default:
                    output.println("Invalid option. Please choose 1, 2, or 3.");
                    break;
            }
        }
    }

    // BUSINESS LOGIC: Check if user can proceed with return flow
    public boolean canProceedWithReturn(String username) {
        User user = userManager.findUserByUsername(username);
        return user != null && user.getBorrowedBooksCount() > 0;
    }

    // UI: Logout current user and clear session
    public void logoutUser(PrintWriter output) {
        logoutUser();
        output.println("You have been logged out successfully.");
    }

    // BUSINESS LOGIC: Logout user
    public void logoutUser() {
        this.currentUser = null;
    }

    // UI: Display main menu options to user
    public void displayUserMenu(PrintWriter output) {
        output.println("\n=== LIBRARY MENU ===");
        output.println("1. Borrow a book");
        output.println("2. Return a book");
        output.println("3. Logout");
        output.print("Choose an option (1-3): ");
        output.flush();
    }

    // UI: Display how many books the user currently has borrowed
    public void displayUserBookCount(User user, PrintWriter output) {
        int count = user.getBorrowedBooksCount();
        if (count == 1) {
            output.println("You currently have 1 book borrowed.");
        } else {
            output.println("You currently have " + count + " books borrowed.");
        }
    }

    // UI: Display full library catalogue with formatted table
    public void displayFullCatalogue(PrintWriter output) {
        output.println("\n=== LIBRARY CATALOGUE ===");
        output.println(String.format("%-4s | %-35s | %-20s | %-15s",
                "ID", "Title", "Author", "Status"));
        output.println("--------------------------------------------------------------------------");

        for (int i = 0; i < catalogue.getCatalogueSize(); i++) {
            Book book = catalogue.getBook(i);
            String displayStatus = getDisplayStatusForCurrentUser(book);

            output.println(String.format("%-4d | %-35s | %-20s | %-15s",
                    (i + 1), book.getTitle(), book.getAuthor(), displayStatus));
        }
        output.flush();
    }

    public String getDisplayStatusForCurrentUser(Book book) {
        String displayStatus;

        if ("On Hold".equals(book.getStatus())) {
            // If current user is the next holder -> show "Available" to them
            if (currentUser != null && currentUser.equals(book.getNextHolder())) {
                displayStatus = "Available";
            } else {
                // For everyone else -> show "On Hold"
                displayStatus = "On Hold";
            }
        } else {
            // For Checked Out or Available -> use the actual status
            displayStatus = book.getDisplayStatus();
        }
        return displayStatus;
    }

    // UI: Prompt user to select a book by number and then validate selection
    private Book selectBook(Scanner input, PrintWriter output) {
        output.print("Enter book number to borrow (1-20): ");
        output.flush();
        String bookNumSelection = input.nextLine();

        Book selectedBook = validateBookSelection(bookNumSelection);
        if (selectedBook == null) {
            output.println("Invalid book selection. Please try again.");
        }
        return selectedBook;
    }

    // UI: Complete book borrowing process
    public boolean processBookSelectionAndConfirmation(User user, Scanner input, PrintWriter output) {
        Book selectedBook = selectBook(input, output);
        if (selectedBook == null) {
            return false;
        }

        String availabilityCheck = checkBookAvailability(user.getUsername(), selectedBook.getTitle());

        switch (availabilityCheck) {
            case "CAN_BORROW":
                return processBorrowing(user, selectedBook, input, output);
            case "BOOK_UNAVAILABLE":
            case "AT_BORROWING_LIMIT":
                output.println(translateToUIMessage(availabilityCheck, selectedBook.getTitle()));
                return offerHoldOption(user, selectedBook, input, output);
            case "ALREADY_HAS_BOOK":
            case "ALREADY_HAS_HOLD":
            case "USER_NOT_FOUND":
            case "BOOK_NOT_FOUND":
                output.println(translateToUIMessage(availabilityCheck, selectedBook.getTitle()));
                return false;
            default:
                return false;
        }
    }

    // UI: translate business logic codes to UI messages for printing output
    private String translateToUIMessage(String businessCode, String bookTitle) {
        switch (businessCode) {
            case "ALREADY_HAS_BOOK":
                return "You already have this book checked out.";
            case "ALREADY_HAS_HOLD":
                return "You already have a hold on this book.";
            case "BOOK_UNAVAILABLE":
                return "This book is currently unavailable.";
            case "AT_BORROWING_LIMIT":
                return "You have reached the 3-book borrowing limit.";
            case "USER_NOT_FOUND":
                return "User not found.";
            case "BOOK_NOT_FOUND":
                return "Book '" + bookTitle + "' not found.";
            default:
                return "Unexpected error.";
        }
    }

    // UI: Validate user's book borrow selection
    private Book validateBookSelection(String selection) {
        int bookNumber;
        try {
            bookNumber = Integer.parseInt(selection);
        } catch (NumberFormatException e) {
            return null;
        }
        if (bookNumber >= 1 && bookNumber <= catalogue.getCatalogueSize()) {
            return catalogue.getBook(bookNumber - 1);
        }
        return null;
    }

    // UI: Process book borrowing
    private boolean processBorrowing(User user, Book selectedBook, Scanner input, PrintWriter output) {
        output.println("\n=== BORROWING CONFIRMATION ===");
        output.println("Selected Book: " + selectedBook.getTitle() + " by " + selectedBook.getAuthor());
        output.println("Borrowing Period: 14 days");
        output.print("Confirm borrowing? (yes/no): ");
        output.flush();

        // confirms borrowing transaction
        String confirmation = input.nextLine().trim().toLowerCase();
        if ("yes".equals(confirmation) || "y".equals(confirmation)) {
            String result = borrowBook(user.getUsername(), selectedBook.getTitle());
            if ("SUCCESS".equals(result)) {
                output.println("Book borrowed successfully!");
                String dueDate = selectedBook.getDueDate();
                output.println("Due date: " + dueDate);
                return true;
            } else {
                output.println("Error: " + result);
                return false;
            }
        } else {
            output.println("Borrowing cancelled.");
            return false;
        }
    }

    // UI: Pause for user acknowledgment before continuing
    void processCompletionAcknowledgment(Scanner input, PrintWriter output) {
        output.println("\nAcknowledged. Press Enter to continue...");
        input.nextLine();
    }

    // UI: Offer user option to place hold
    private boolean offerHoldOption(User user, Book selectedBook, Scanner input, PrintWriter output) {
        output.print("Would you like to place a hold? (yes/no): ");
        output.flush();

        String holdChoice = input.nextLine().trim().toLowerCase();
        if (holdChoice.equalsIgnoreCase("yes") || holdChoice.equalsIgnoreCase("y")){
            String result = placeHold(user.getUsername(), selectedBook.getTitle());
            if ("SUCCESS".equals(result)) {
                output.println("Hold placed successfully. You are position #" +
                        selectedBook.getHoldQueueSize() + " in line.");
                return true; // Hold was successfully placed
            } else if ("ALREADY_HAS_HOLD".equals(result)) {
                output.println(translateToUIMessage(result, selectedBook.getTitle()));
            } else {
                output.println("Error placing hold: " + result);
            }
        } else {
            output.println("No hold placed.");
        }
        return false;
    }

    // UI: Display list of books currently borrowed by user
    public boolean displayBorrowedBooks(User user, PrintWriter output) {
        ArrayList<Book> borrowedBooks = user.getBorrowedBooks();
         output.println("\nYou currently have " + borrowedBooks.size() + (borrowedBooks.size() == 1 ? " book" : " books")+ " borrowed:");
            output.println("Select a book to return:");
            for (int i = 0; i < borrowedBooks.size(); i++) {
                Book book = borrowedBooks.get(i);
                output.println((i + 1) + ". " + book.getTitle() + " by " + book.getAuthor() +
                        " (Due: " + book.getDueDate());
            }
            return true; //continue with return steps
    }

    // UI: Prompt user to select which borrowed book to return
    public boolean selectBookToReturn(Scanner input, PrintWriter output) {
        ArrayList<Book> borrowedBooks = this.currentUser.getBorrowedBooks();

        output.print("Enter book number: ");
        output.flush();
        String bookNumSelection = input.nextLine();

        try {
            int selection = Integer.parseInt(bookNumSelection);
            if (selection < 1 || selection > borrowedBooks.size()) {
                output.println("Invalid selection. Please choose a number between 1 and " + borrowedBooks.size());
                return false;
            }
            //Store the selected book for the return process
            this.selectedReturnBook = borrowedBooks.get(selection - 1);
            return true;

        } catch (NumberFormatException e) {
            output.println("Invalid selection. Please enter a number.");
            return false;
        }
    }

    // UI: Process book return transaction and handle holds
    public boolean processBookReturn(Book book, PrintWriter output) {
        String result = returnBook(currentUser.getUsername(), book.getTitle());

        if (result.startsWith("SUCCESS")) {
            output.println("Book returned successfully.");
            return true;
        } else {
            output.println("Error returning book: " + result);
            return false;
        }
    }
    // BUSINESS LOGIC: Check for hold notifications for specific book
    public boolean checkNotificationsForBook(User user, String bookTitle) {
        Book book = findBookByTitle(bookTitle);
        if (book == null) return false;

        return "On Hold".equals(book.getStatus()) &&
                book.getCurrentBorrower() == null &&
                user.equals(book.getNextHolder());
    }

    // UI: Check and notify user if any of their held books have become available
    void checkHoldNotifications(User user, PrintWriter output) {
        boolean hasNotifications = false;

        for (Book book : catalogue.getCatalogue()) {
            if (checkNotificationsForBook(user, book.getTitle())) {

                if (!hasNotifications) {
                    output.println("\n=== HOLD NOTIFICATIONS ===");
                    hasNotifications = true;
                }

                output.println("• \"" + book.getTitle() + "\" by " + book.getAuthor() +
                        " is now available for you to borrow!");
                output.println("  You can borrow it from the main menu.");
            }
        }

        if (hasNotifications) {
            output.println("========================");
        }
    }

    // BUSINESS LOGIC: Check if book is checked out to specific user
    public boolean isBookCheckedOutToUser(String bookTitle, String username) {
        Book book = findBookByTitle(bookTitle);
        User user = userManager.findUserByUsername(username);

        if (book == null || user == null) {
            return false;
        }

        // Check if the book is checked out and the current borrower is the specified user
        return "Checked Out".equals(book.getStatus()) &&
                user.equals(book.getCurrentBorrower());
    }

    public int getBorrowedBooksCount(String username) {
        User user = userManager.findUserByUsername(username);
        return user.getBorrowedBooksCount();
    }

    public boolean isBookAvailable(String bookTitle) {
        Book book = findBookByTitle(bookTitle);
        return book != null && "Available".equals(book.getStatus());
    }

    public boolean userHasHold(String bookTitle, String username) {
        Book book = findBookByTitle(bookTitle);
        User user = userManager.findUserByUsername(username);
        return book != null && user != null && book.hasHold(user);
    }

    public boolean isAtBorrowingLimit(String username) {
        return getBorrowedBooksCount(username) >= 3;
    }

    // BUSINESS LOGIC: Check if all books are available
    public boolean areAllBooksAvailable() {
        for (int i = 0; i < catalogue.getCatalogueSize(); i++) {
            Book book = catalogue.getBook(i);
            if (!"Available".equals(book.getStatus())) {
                return false;
            }
        }
        return true;
    }

}