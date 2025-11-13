//package org.example;
//
//import java.io.PrintWriter;
//import java.util.Scanner;
//import java.util.ArrayList;
//
//public class Library {
//    private Catalogue catalogue;
//    private UserManager userManager;
//    private User currentUser;
//
//    private Book selectedReturnBook;
//
//    //MAIN FUNCTION
//    public static void main(String[] args) {
//        System.out.println("---- Library Management System ----");
//        Library library = new Library();
//        library.setUpLibrary();
//        Scanner input = new Scanner(System.in);
//        PrintWriter output = new PrintWriter(System.out, true);
//
//        runLibrarySystem(library, input, output);
//        input.close();
//    }
//
//    // Main system loop that manages multiple user sessions
//    public static void runLibrarySystem(Library library, Scanner input, PrintWriter output) {
//        boolean systemRunning = true;
//
//        while (systemRunning) {
//            User user = library.authenticateUser(input, output);
//            if (user != null) {
//                library.startUserSession(user, input, output);
//            }
//
//            //Ask if another user wants to login
//            output.print("\nWould you like to login again? (yes/no): ");
//            output.flush();
//            String response = input.nextLine().trim().toLowerCase();
//
//            if (!"yes".equals(response) && !"y".equals(response)) {
//                systemRunning = false;
//            }
//        }
//    }
//
//    // Initialize library with books and users
//    public void setUpLibrary() {
//        InitializeLibrary libraryInitializer = new InitializeLibrary();
//        catalogue = libraryInitializer.initializeLibrary();
//
//        userManager = new UserManager();
//        userManager.initializeUsers();
//    }
//
//    // Authenticate user with retry loop until valid credentials provided
//    public User authenticateUser(Scanner input, PrintWriter output) {
//        User authenticatedUser = null;
//        while (authenticatedUser == null) {
//            authenticatedUser = attemptAuthentication(input, output);
//            if (authenticatedUser == null) {
//                output.println("Invalid credentials. Please try again.");
//            }
//        }
//        this.currentUser = authenticatedUser;
//        return authenticatedUser;
//    }
//
//    // Single authentication attempt, prompts for credentials and then validates
//    public User attemptAuthentication(Scanner input, PrintWriter output) {
//        output.println("Please login to access the library");
//
//        output.print("Username: ");
//        output.flush();
//        String username = input.nextLine();
//
//        output.print("Password: ");
//        output.flush();
//        String password = input.nextLine();
//
//        User authenticatedUser = findUserByCredentials(username, password);
//
//        if (authenticatedUser != null) {
//            output.println("\nLogin successful! Welcome, " + authenticatedUser.getUsername() + ".");
//        }
//
//        return authenticatedUser;
//    }
//
//    // Search for user by username and password in user manager
//    private User findUserByCredentials(String username, String password) {
//        for (int i = 0; i < userManager.getUserCount(); i++) {
//            User user = userManager.getUser(i);
//            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
//                return user;
//            }
//        }
//        return null;
//    }
//
//    // Main user session loop
//    public void startUserSession(User user, Scanner input, PrintWriter output) {
//        boolean sessionActive = true;
//
//        // Check if any books on hold have become available and notify
//        checkHoldNotifications(user, output);
//
//        while (sessionActive) {
//            displayUserMenu(output);
//
//            String userChoice = input.nextLine();
//            output.flush();
//
//            switch (userChoice) {
//                case "1":
//                    output.println("You selected option 1: Borrow a book");
//                    displayUserBookCount(user, output);
//                    displayFullCatalogue(output);
//                    boolean borrowSuccess = processBookSelectionAndConfirmation(user, input, output);
//                    if (borrowSuccess) {
//                        processCompletionAcknowledgment(input, output);
//                    }
//                    break;
//                case "2":
//                    output.println("You selected option 2: Return a book");
//                    boolean hasBooks = displayBorrowedBooks(user, output);
//                    if (!hasBooks) {
//                        break; //return to menu
//                    }
//                    boolean returnSelection = selectBookToReturn(input, output);
//                    if (!returnSelection) {
//                        break;
//                    }
//                    boolean returnSuccess = processBookReturn(selectedReturnBook, input, output);
//                    if (returnSuccess) {
//                        processCompletionAcknowledgment(input, output);
//                    }
//
//                    break;
//                case "3":
//                    output.println("You selected option 3: Logout");
//                    logoutUser(output);
//                    sessionActive =false;
//                    break;
//                default:
//                    output.println("Invalid option. Please choose 1, 2, or 3.");
//                    break;
//            }
//        }
//    }
//
//    // Logout current user and clear session
//    public void logoutUser(PrintWriter output) {
//        output.println("You have been logged out successfully.");
//        this.currentUser = null;
//    }
//
//    // Display main menu options to user
//    public void displayUserMenu(PrintWriter output) {
//        output.println("\n=== LIBRARY MENU ===");
//        output.println("1. Borrow a book");
//        output.println("2. Return a book");
//        output.println("3. Logout");
//        output.print("Choose an option (1-3): ");
//        output.flush();
//    }
//
//    // GETTER METHODS
//    public User getCurrentUser() {
//        return currentUser;
//    }
//
//    public Catalogue getCatalogue() {
//        return catalogue;
//    }
//
//    public UserManager getUserManager() {
//        return userManager;
//    }
//
//    // Display how many books the user currently has borrowed
//    public void displayUserBookCount(User user, PrintWriter output) {
//        int count = user.getBorrowedBooksCount();
//        if (count == 1) {
//            output.println("You currently have 1 book borrowed.");
//        } else {
//            output.println("You currently have " + count + " books borrowed.");
//        }
//    }
//
//    // Display full library catalogue with formatted table
//    public void displayFullCatalogue(PrintWriter output) {
//        output.println("\n=== LIBRARY CATALOGUE ===");
//        output.println(String.format("%-4s | %-35s | %-20s | %-15s",
//                "ID", "Title", "Author", "Status"));
//        output.println("--------------------------------------------------------------------------");
//
//        for (int i = 0; i < catalogue.getCatalogueSize(); i++) {
//            Book book = catalogue.getBook(i);
//            String displayStatus;
//
//            if ("On Hold".equals(book.getStatus())) {
//                // If current user is the next holder -> show "Available" to them
//                if (currentUser != null && currentUser.equals(book.getNextHolder())) {
//                    displayStatus = "Available";
//                } else {
//                    // For everyone else -> show "On Hold"
//                    displayStatus = "On Hold";
//                }
//            } else {
//                // For Checked Out or Available -> use the actual status
//                displayStatus = book.getDisplayStatus();
//            }
//
//            output.println(String.format("%-4d | %-35s | %-20s | %-15s",
//                    (i + 1), book.getTitle(), book.getAuthor(), displayStatus));
//        }
//        output.flush();
//    }
//
//    // Prompt user to select a book by number and validate selection
//    private Book selectBook(Scanner input, PrintWriter output) {
//        output.print("Enter book number to borrow (1-20): ");
//        output.flush();
//        String bookNumSelection = input.nextLine();
//
//        Book selectedBook = validateBookSelection(bookNumSelection);
//        if (selectedBook == null) {
//            output.println("Invalid book selection. Please try again.");
//        }
//        return selectedBook;
//    }
//
//    // Complete book borrowing process
//    public boolean processBookSelectionAndConfirmation(User user, Scanner input, PrintWriter output) {
//        Book selectedBook = selectBook(input, output);
//        if (selectedBook == null) {
//            return false;
//        }
//
//        // Validate book availability and borrower eligibility
//        String availabilityCheck = checkBookAvailability(user, selectedBook, input, output);
//
//        switch (availabilityCheck) {
//            case "CAN_BORROW":
//                return processBorrowing(user, selectedBook, input, output);
//
//            case "CAN_HOLD":
//                return offerHoldOption(user, selectedBook, input, output);
//
//            case "CANNOT_BORROW":
//                return false;
//
//            default:
//                return false;
//        }
//    }
//
//    // Validate user's book borrow selection
//    private Book validateBookSelection(String selection) {
//        int bookNumber;
//        try {
//            bookNumber = Integer.parseInt(selection);
//        } catch (NumberFormatException e) {
//            return null;
//        }
//        if (bookNumber >= 1 && bookNumber <= catalogue.getCatalogueSize()) {
//            return catalogue.getBook(bookNumber - 1);
//        }
//
//        return null;
//    }
//
//    // Check if user can borrow selected book based on multiple conditions
//    private String checkBookAvailability(User user, Book selectedBook, Scanner input, PrintWriter output) {
//        String status = selectedBook.getStatus();
//
//        // Case 1: User already has this book checked out
//        if ("Checked Out".equals(status) && user.equals(selectedBook.getCurrentBorrower())) {
//            output.println("You already have this book checked out.");
//            return "CANNOT_BORROW";
//        }
//
//        // Case 2: User already has a hold on this book (but not next in line)
//         if (selectedBook.hasHold(user) &&
//                 selectedBook.getCurrentBorrower() != null) {
//             output.println("You already have a hold on this book.");
//             return "CANNOT_BORROW";
//         }
//
//        // Case 3: Book is On Hold but user is the next holder -> they can borrow it (if under limit)
//        if ("On Hold".equals(status) &&
//                selectedBook.getCurrentBorrower() == null &&
//                user.equals(selectedBook.getNextHolder())) {
//            if (user.getBorrowedBooksCount() >= 3) {
//                output.println("You have reached the 3-book borrowing limit.");
//                return "CANNOT_BORROW";
//            }
//            return "CAN_BORROW";
//        }
//
//        // Case 4: Book is unavailable (Checked Out or On Hold for someone else)
//        if ((status.equals("Checked Out") || status.equals("On Hold")) && !selectedBook.hasHold(user)) {
//            output.println("This book is currently unavailable.");
//            return "CAN_HOLD";
//        }
//
//        // Case 5: Book is available but user is at 3-book borrowing limit
//        if (status.equals("Available") && user.getBorrowedBooksCount() >= 3) {
//            output.println("You have reached the 3-book borrowing limit.");
//            return "CAN_HOLD";
//        }
//
//        // Case 6: Book is available and user is under 3-book borrowing limit -> can borrow
//        return "CAN_BORROW";
//    }
//
//    // Process book borrowing
//    private boolean processBorrowing(User user, Book selectedBook, Scanner input, PrintWriter output) {
//        output.println("\n=== BORROWING CONFIRMATION ===");
//        output.println("Selected Book: " + selectedBook.getTitle() + " by " + selectedBook.getAuthor());
//        output.println("Borrowing Period: 14 days");
//        output.print("Confirm borrowing? (yes/no): ");
//        output.flush();
//
//        // confirms borrowing transaction
//        String confirmation = input.nextLine().trim().toLowerCase();
//        if ("yes".equals(confirmation) || "y".equals(confirmation)) {
//            output.println("Book borrowed successfully!");
//            // Record the transaction
//            selectedBook.borrowBook(user);
//            user.borrowBook(selectedBook);
//
//            // Display borrowing confirmation with due date
//            String dueDate = selectedBook.getDueDate();
//            output.println("Due date: " + dueDate+ ")");
//
//            return true;
//        } else {
//            output.println("Borrowing cancelled.");
//            return false;
//        }
//    }
//
//    // Pause for user acknowledgment before continuing
//    void processCompletionAcknowledgment(Scanner input, PrintWriter output) {
//        output.println("\nAcknowledged. Press Enter to continue...");
//        input.nextLine();
//    }
//
//    // Offer user option to place hold
//    private boolean offerHoldOption(User user, Book selectedBook, Scanner input, PrintWriter output) {
//        output.print("Would you like to place a hold? (yes/no): ");
//        output.flush();
//
//        String holdChoice = input.nextLine().trim().toLowerCase();
//        if (holdChoice.equalsIgnoreCase("yes") || holdChoice.equalsIgnoreCase("y")){
//            selectedBook.addHold(user);
//            output.println("Hold placed successfully. You are position #" +
//                    selectedBook.getHoldQueueSize() + " in line.");
//            return false;
//        } else {
//            output.println("No hold placed.");
//            return false;
//        }
//    }
//
//    // Display list of books currently borrowed by user
//    public boolean displayBorrowedBooks(User user, PrintWriter output) {
//        ArrayList<Book> borrowedBooks = user.getBorrowedBooks();
//
//        if (borrowedBooks.isEmpty()) {
//            output.println("No books currently borrowed.");
//            output.println("Returning to main menu...");
//            return false; //back to menu
//        } else {
//            output.println("\nYou currently have " + borrowedBooks.size() + (borrowedBooks.size() == 1 ? " book" : " books")+ " borrowed:");
//            output.println("Select a book to return:");
//            for (int i = 0; i < borrowedBooks.size(); i++) {
//                Book book = borrowedBooks.get(i);
//                output.println((i + 1) + ". " + book.getTitle() + " by " + book.getAuthor() +
//                        " (Due: " + book.getDueDate());
//            }
//            return true; //continue with return steps
//        }
//    }
//
//    // Prompt user to select which borrowed book to return
//    public boolean selectBookToReturn(Scanner input, PrintWriter output) {
//        ArrayList<Book> borrowedBooks = this.currentUser.getBorrowedBooks();
//
//        output.print("Enter book number: ");
//        output.flush();
//        String bookNumSelection = input.nextLine();
//
//        try {
//            int selection = Integer.parseInt(bookNumSelection);
//            if (selection < 1 || selection > borrowedBooks.size()) {
//                output.println("Invalid selection. Please choose a number between 1 and " + borrowedBooks.size());
//                return false;
//            }
//            //Store the selected book for the return process
//            this.selectedReturnBook = borrowedBooks.get(selection - 1);
//            return true;
//
//        } catch (NumberFormatException e) {
//            output.println("Invalid selection. Please enter a number.");
//            return false;
//        }
//    }
//
//    public void setCurrentUser(User user) {
//        this.currentUser = user;
//    }
//
//    // Process book return transaction and handle holds
//    public boolean processBookReturn(Book book, Scanner input, PrintWriter output) {
//        //Check for pending holds on the book
//        boolean hasHolds = book.hasHolds();
//
//        if (hasHolds) {
//            // 3a.1 Update status to On Hold and reserve for next borrower
//            book.setStatus("On Hold");
//
//            output.println("Book returned successfully.");
//
//        } else {
//            // 4. Update status to Available
//            book.setStatus("Available");
//            output.println("Book returned successfully.");
//        }
//
//        // 3a.4 & 4: Remove book from borrower's account
//        this.currentUser.returnBook(book);
//        book.setCurrentBorrower(null);
//        book.setDueDate(null);
//
//        return true;
//    }
//
//    // Check and notify user if any of their held books have become available
//    void checkHoldNotifications(User user, PrintWriter output) {
//        boolean hasNotifications = false;
//
//        for (Book book : catalogue.getCatalogue()) {
//            if ("On Hold".equals(book.getStatus()) &&
//                    book.getCurrentBorrower() == null &&
//                    user.equals(book.getNextHolder())) {
//                if (!hasNotifications) {
//                    output.println("\n=== HOLD NOTIFICATIONS ===");
//                    hasNotifications = true;
//                }
//                output.println("• \"" + book.getTitle() + "\" by " + book.getAuthor() +
//                        " is now available for you to borrow!");
//                output.println("  You can borrow it from the main menu.");
//            }
//        }
//
//        if (hasNotifications) {
//            output.println("========================");
//        }
//    }
//
//}