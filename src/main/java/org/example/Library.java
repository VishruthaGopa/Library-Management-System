package org.example;

import java.io.PrintWriter;
import java.util.Scanner;
import java.util.ArrayList;

public class Library {
    private Catalogue catalogue;
    private UserManager userManager;
    private User currentUser;

    private Book selectedReturnBook;

    //MAIN FUNCTION
    public static void main(String[] args) {
        System.out.println("---- Library Management System ----");
        Library library = new Library();
        library.setUpLibrary();
        Scanner input = new Scanner(System.in);
        PrintWriter output = new PrintWriter(System.out, true);

        runLibrarySystem(library, input, output);
        input.close();
    }

    public static void runLibrarySystem(Library library, Scanner input, PrintWriter output) {
        boolean systemRunning = true;

        while (systemRunning) {
            User user = library.authenticateUser(input, output);
            if (user != null) {
                library.startUserSession(user, input, output);
            }

            //Ask if another user wants to login
            output.print("\nWould you like to login again? (yes/no): ");
            output.flush();
            String response = input.nextLine().trim().toLowerCase();

            if (!"yes".equals(response) && !"y".equals(response)) {
                systemRunning = false;
            }
        }
    }

    public void setUpLibrary() {
        InitializeLibrary libraryInitializer = new InitializeLibrary();
        catalogue = libraryInitializer.initializeLibrary();

        userManager = new UserManager();
        userManager.initializeUsers();
    }

    public User authenticateUser(Scanner input, PrintWriter output) {
        User authenticatedUser = null;
        while (authenticatedUser == null) {
            authenticatedUser = attemptAuthentication(input, output);
            if (authenticatedUser == null) {
                output.println("Invalid credentials. Please try again.");
            }
        }
        return authenticatedUser;
    }

    public User attemptAuthentication(Scanner input, PrintWriter output) {
        output.println("Please login to access the library");

        output.print("Username: ");
        output.flush();
        String username = input.nextLine();

        output.print("Password: ");
        output.flush();
        String password = input.nextLine();

        User authenticatedUser = findUserByCredentials(username, password);

        if (authenticatedUser != null) {
            output.println("\nLogin successful! Welcome, " + authenticatedUser.getUsername() + ".");
        }

        return authenticatedUser;
    }

    private User findUserByCredentials(String username, String password) {
        for (int i = 0; i < userManager.getUserCount(); i++) {
            User user = userManager.getUser(i);
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public void startUserSession(User user, Scanner input, PrintWriter output) {
        this.currentUser = user;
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
                    boolean hasBooks = displayBorrowedBooks(user, output);
                    if (!hasBooks) {
                        break; //return to menu
                    }
                    boolean returnSelection = selectBookToReturn(input, output);
                    if (!returnSelection) {
                        break;
                    }
                    boolean returnSuccess = processBookReturn(selectedReturnBook, input, output);
                    if (returnSuccess) {
                        processCompletionAcknowledgment(input, output);
                    }

                    break;
                case "3":
                    output.println("You selected option 3: Logout");
                    output.println("You have been logged out successfully.");
                    this.currentUser = null;
                    sessionActive =false;
                    break;
                default:
                    output.println("Invalid option. Please choose 1, 2, or 3.");
                    break;
            }
        }
    }

    public void displayUserMenu(PrintWriter output) {
        output.println("\n=== LIBRARY MENU ===");
        output.println("1. Borrow a book");
        output.println("2. Return a book");
        output.println("3. Logout");
        output.print("Choose an option (1-3): ");
        output.flush();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public Catalogue getCatalogue() {
        return catalogue;
    }

    public UserManager getUserManager() {
        return userManager;
    }

    public void displayUserBookCount(User user, PrintWriter output) {
        int count = user.getBorrowedBooksCount();
        if (count == 1) {
            output.println("You currently have 1 book borrowed.");
        } else {
            output.println("You currently have " + count + " books borrowed.");
        }
    }

    public void displayFullCatalogue(PrintWriter output) {
        output.println("\n=== LIBRARY CATALOGUE ===");
        output.println(String.format("%-4s | %-35s | %-20s | %-15s",
                "ID", "Title", "Author", "Status"));
        output.println("--------------------------------------------------------------------------");

        for (int i = 0; i < catalogue.getCatalogueSize(); i++) {
            Book book = catalogue.getBook(i);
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

            output.println(String.format("%-4d | %-35s | %-20s | %-15s",
                    (i + 1), book.getTitle(), book.getAuthor(), displayStatus));
        }
        output.flush();
    }

    // Extract book selection number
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

    public boolean processBookSelectionAndConfirmation(User user, Scanner input, PrintWriter output) {
        Book selectedBook = selectBook(input, output);
        if (selectedBook == null) {
            return false;
        }

        // Validate book availability and borrower eligibility
        String availabilityCheck = checkBookAvailability(user, selectedBook, input, output);

        switch (availabilityCheck) {
            case "CAN_BORROW":
                return processBorrowing(user, selectedBook, input, output);

            case "CAN_HOLD":
                return offerHoldOption(user, selectedBook, input, output);

            case "CANNOT_BORROW":
                return false;

            default:
                return false;
        }
    }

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

     private String checkBookAvailability(User user, Book selectedBook, Scanner input, PrintWriter output) {
        String status = selectedBook.getStatus();

        //Case 6a.3 - this user currently has this book checked out
        if ("Checked Out".equals(status) && user.equals(selectedBook.getCurrentBorrower())) {
            output.println("You already have this book checked out.");
            return "CANNOT_BORROW";
        }

        //Case: Book is On Hold but user is the next holder -> they can borrow it
        if ("On Hold".equals(status) &&
                selectedBook.getCurrentBorrower() == null &&
                user.equals(selectedBook.getNextHolder())) {
            return "CAN_BORROW";
        }

        //Case 6a.2 — User already has a hold on this book (but not next in line)
        if (selectedBook.hasHold(user) &&
                selectedBook.getCurrentBorrower() != null) {
            output.println("You already have a hold on this book.");
            return "CANNOT_BORROW";
        }

        //Case 6a.1 — Book is unavailable (Checked Out or On Hold for someone else)
        if ((status.equals("Checked Out") || status.equals("On Hold")) && !selectedBook.hasHold(user)) {
            output.println("This book is currently unavailable.");
            return "CAN_HOLD";
        }

        //Case 6a.4 — Book is available but user is at 3-book borrowing limit
        if (status.equals("Available") && user.getBorrowedBooksCount() >= 3) {
            output.println("You have reached the 3-book borrowing limit.");
            return "CAN_HOLD";
        }

        //book is available and user can borrow
        return "CAN_BORROW";
    }

    //  display borrowing details for confirmation
    private boolean processBorrowing(User user, Book selectedBook, Scanner input, PrintWriter output) {
        output.println("\n=== BORROWING CONFIRMATION ===");
        output.println("Selected Book: " + selectedBook.getTitle() + " by " + selectedBook.getAuthor());
        output.println("Loan Period: 14 days");
        output.print("Confirm borrowing? (yes/no): ");
        output.flush();

        // confirms borrowing transaction
        String confirmation = input.nextLine().trim().toLowerCase();
        if ("yes".equals(confirmation) || "y".equals(confirmation)) {
            output.println("Book borrowed successfully!");
            // Record the transaction
            selectedBook.borrowBook(user);
            user.borrowBook(selectedBook);

            // Display borrowing confirmation with due date
            String dueDate = selectedBook.getDueDate();
            output.println("Due date: " + dueDate);

            return true;
        } else {
            output.println("Borrowing cancelled.");
            return false;
        }
    }

    void processCompletionAcknowledgment(Scanner input, PrintWriter output) {
        output.println("\nAcknowledged. Press Enter to continue...");
        input.nextLine();
    }

    private boolean offerHoldOption(User user, Book selectedBook, Scanner input, PrintWriter output) {
        output.print("Would you like to place a hold? (yes/no): ");
        output.flush();

        String holdChoice = input.nextLine().trim().toLowerCase();
        if (holdChoice.equalsIgnoreCase("yes") || holdChoice.equalsIgnoreCase("y")){
            selectedBook.addHold(user);
            output.println("Hold placed successfully. You are position #" +
                    selectedBook.getHoldQueueSize() + " in line.");
            return false;
        } else {
            output.println("No hold placed.");
            return false;
        }
    }

    public boolean displayBorrowedBooks(User user, PrintWriter output) {
        ArrayList<Book> borrowedBooks = user.getBorrowedBooks();

        if (borrowedBooks.isEmpty()) {
            output.println("No books currently borrowed.");
            output.println("Returning to main menu...");
            return false; //back to menu
        } else {
            output.println("\nYou currently have " + borrowedBooks.size() + (borrowedBooks.size() == 1 ? " book" : " books")+ " borrowed:");
            output.println("Select a book to return:");
            for (int i = 0; i < borrowedBooks.size(); i++) {
                Book book = borrowedBooks.get(i);
                output.println((i + 1) + ". " + book.getTitle() + " by " + book.getAuthor() +
                        " (Due: " + book.getDueDate());
            }
            return true; //continue with return steps
        }
    }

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

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public boolean processBookReturn(Book book, Scanner input, PrintWriter output) {
        //Check for pending holds on the book
        boolean hasHolds = book.hasHolds();

        if (hasHolds) {
            // 3a.1 Update status to On Hold and reserve for next borrower
            book.setStatus("On Hold");
            User nextHolder = book.getNextHolder();

            output.println("Book returned successfully.");

        } else {
            // 4. Update status to Available
            book.setStatus("Available");
            output.println("Book returned successfully.");
        }

        // 3a.4 & 4: Remove book from borrower's account
        this.currentUser.returnBook(book);
        book.setCurrentBorrower(null);
        book.setDueDate(null);

        return true;
    }

    void checkHoldNotifications(User user, PrintWriter output) {
        boolean hasNotifications = false;

        for (Book book : catalogue.getCatalogue()) {
            if ("On Hold".equals(book.getStatus()) &&
                    book.getCurrentBorrower() == null &&
                    user.equals(book.getNextHolder())) {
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

}