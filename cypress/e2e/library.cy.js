// cypress/e2e/library.cy.js

describe('Library Book Management System', () => {

  beforeEach(() => {
    // Reset the library to initial state so that each test starts with a clean slate
    cy.request('POST', 'http://localhost:3000/api/reset');
    cy.visit('http://localhost:3000');
  });

  it('Should allow one user to borrow a book, making it unavailable to others, then available again after return (A1_scenario)', () => {
    // Login as Alice
    cy.login('alice', "pass123");// custom command

    // Checks URL contains '/library'
    // Verifies login redirect works to the main library page
    cy.url().should('include', '/library');

    // Checks welcome message contains Alice's name
    // Verifies user authentication works for first user in borrow-return cycle
    cy.get('[data-testid="welcome-message"]')
      .should('be.visible')
      .and('contain', 'Welcome back')
      .and('contain', 'alice');

    // Checks Harry Potter shows as "Available" initially
    // Verifies book starts in available state before any borrowing occurs
    cy.get('#book-row-Harry-Potter').within(() => {
      cy.get('[data-testid="book-status"]').should('contain', 'Available');
    });

    // Alice borrows "Harry Potter"
    cy.get('[data-testid="borrow-Harry Potter"]').click();

    // Checks success message appears after borrowing
    // Verifies borrow operation completes successfully for first user
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book borrowed successfully');

    // Checks book status updates to "Checked Out"
    // Verifies borrowed book becomes unavailable to others
    cy.get('#book-row-Harry-Potter').within(() => {
      cy.get('[data-testid="book-status"]').should('contain', 'Checked Out');
    });

    // Checks book title appears in Alice's borrowed list
    // Verifies the borrowed book is associated with Alice's account
    cy.get('#borrowedBody').within(() => {
      cy.get('[data-testid="borrowed-book-title"]').should('contain', 'Harry Potter');
    });

    // Checks due date exists for the borrowed book
    // Verifies system assigns a due date when book is borrowed
    cy.get('#borrowedBody').within(() => {
      cy.get('[data-testid="book-due-date"]').should('exist');
    });

    // Check borrowed count increases to 1/3
    // Verifies the borrowing limit counter updated correctly
    cy.get('#borrowedCount').should('contain', '1/3');

    // Logout Alice
    cy.get('[data-testid="logout-button"]').click();

    // Login as Bob
    cy.login('bob', "pass456");

    // Checks URL contains '/library' for second user
    // Ensures login works for second user testing unavailable book access
    cy.url().should('include', '/library');

    // Checks welcome message contains Bob's name
    // Verifies user authentication works for second user
    cy.get('[data-testid="welcome-message"]')
      .should('be.visible')
      .and('contain', 'Welcome back')
      .and('contain', 'bob');

    // Checks book shows as "Checked Out" to second user
    // Verifies borrowed book is unavailable to other users
    cy.get('#book-row-Harry-Potter').within(() => {
      cy.get('[data-testid="book-status"]').should('contain', 'Checked Out');
    });

    // Bob attempts to borrow the unavailable book
    cy.get('[data-testid="borrow-Harry Potter"]').click();

    // Checks error message appears when borrowing unavailable book
    // Verifies system prevents multiple users from borrowing same book
    cy.get('[data-testid="error-message"]')
      .should('be.visible')
      .and('contain', 'unavailable');

    cy.get('#book-row-Harry-Potter').within(() => {
      // Checks hold prompt appears
      // Verifies users are offered to place holds on unavailable books
      cy.get('[data-testid="hold-prompt-Harry Potter"]').should('be.visible');

      // Checks borrow button is disabled for checked out book
      // Verifies the borrow button is visually there but not functional as the book is unavailable
      cy.get('[data-testid="borrow-disabled-Harry Potter"]').should('be.disabled');

      // Bob clicks 'No' to decline the hold
      cy.get('[data-testid="hold-no-Harry Potter"]').click();
    });

    // Checks hold prompt disappears after declining
    // Verifies UI updates correctly and removes hold option after user declines
    cy.get('#book-row-Harry-Potter').within(() => {
      cy.get('[data-testid="hold-prompt-Harry Potter"]').should('not.exist');
    });

    // Logout Bob
    cy.get('[data-testid="logout-button"]').click();

    // Login back as Alice
    cy.login('alice', "pass123");

    // Checks URL contains '/library' after first user's login
    // Verifies Alice's re-login redirected to the correct page
    cy.url().should('include', '/library');

    // Checks welcome message contains Alice's name again
    // Verifies user can return to complete the borrow-return cycle
    cy.get('[data-testid="welcome-message"]')
      .should('be.visible')
      .and('contain', 'Welcome back')
      .and('contain', 'alice');

    // Alice returns "Harry Potter"
    cy.get('[data-testid="return-Harry Potter"]').click();

    // Checks success message appears after returning book
    // Verifies the return operation completed successfully
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book returned successfully');

    // Checks book status returns to "Available"
    // Verifies returned book becomes available to other users
    cy.get('#book-row-Harry-Potter').within(() => {
      cy.get('[data-testid="book-status"]').should('contain', 'Available');
    });

    // Checks "No books borrowed" message appears
    // Verifies Alice has no borrowed books after returning book (user's borrowed list updates)
    cy.get('#noBooksMessage').should('be.visible').and('contain', 'No books currently borrowed');

    // Checks borrowed table has 'hidden' class
    // Verifies UI hides empty borrowed books section
    cy.get('#borrowedTable').should('have.class', 'hidden');

    // Checks borrowed count decreased to 0/3
    // Verifies the borrowing limit counter updated after return
    cy.get('#borrowedCount').should('contain', '0/3');

    // Logout Alice
    cy.get('[data-testid="logout-button"]').click();

    // Login as Bob again
    cy.login('bob', "pass456");

    // Checks URL contains '/library' after Bob's second login
    // Ensures second user can login to test book availability after return
    cy.url().should('include', '/library');

    // Checks welcome message contains Bob's name again
    // Verifies second user session works for final borrow attempt
    cy.get('[data-testid="welcome-message"]')
      .should('be.visible')
      .and('contain', 'Welcome back')
      .and('contain', 'bob');

    // Checks Bob can now see "Harry Potter" as Available
    // Verifies the book is available to other users after return
    cy.get('#book-row-Harry-Potter').within(() => {
      cy.get('[data-testid="book-status"]').should('contain', 'Available');
    });

    // Bob successfully borrows the book
    cy.get('[data-testid="borrow-Harry Potter"]').click();

    // Checks Bob's success message after borrowing
    // Verifies Bob can borrow the book after Alice returned it
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book borrowed successfully');

    cy.get('#borrowedBody').within(() => {
      // Checks the book appears in Bob's borrowed books section
      // Verifies second user can borrow book after it's returned
      cy.get('[data-testid="borrowed-book-title"]').should('contain', 'Harry Potter');
      
      // Checks due date exists for Bob's borrowed book
      // Verifies system assigns due date to second user's borrowed book
      cy.get('[data-testid="book-due-date"]').should('exist');
    });

    // Checks borrowed counter shows 1/3 for second user
    // Verifies the borrowing counter is tracking Bob's borrows correctly
    cy.get('#borrowedCount').should('contain', '1/3');
  });

  it('Should process multiple holds in FIFO order with proper notifications (multiple_holds_queue_processing)', () => {
    // Login as Alice (custom command)
    cy.login('alice', 'pass123');
    
    // Checks URL contains '/library' for first user login
    // Verifies login redirect works to main library page
    cy.url().should('include', '/library');

    // Alice borrows the book to make it unavailable
    cy.get('[data-testid="borrow-1984"]').click();
    
    // Checks success message appears after Alice borrows book
    // Verifies first user can borrow book to start the hold scenario
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book borrowed successfully');

    // Checks book appears in Alice's borrowed list
    // Verifies that system tracks which user has borrowed the book
    cy.get('#borrowedBody').within(() => {
      cy.get('[data-testid="borrowed-book-title"]').should('contain', '1984');
    });

    // Logout Alice
    cy.get('[data-testid="logout-button"]').click();

    // Login as Bob and place a hold on the unavailable book
    cy.login('bob', 'pass456');
    
    // Checks URL contains '/library' for second user login
    // Ensures second user can access the main library page to test hold functionality
    cy.url().should('include', '/library');

    // Checks book shows as "Checked Out" to Bob
    // Verifies borrowed book is unavailable to other users
    cy.get('#book-row-1984').within(() => {
      cy.get('[data-testid="book-status"]').should('contain', 'Checked Out');
    });

    // Bob attempts to borrow and gets hold option
    cy.get('[data-testid="borrow-1984"]').click();
    
    // Checks error message appears when trying to borrow unavailable book
    // Verifies system prevents borrowing of checked out books
    cy.get('[data-testid="error-message"]')
      .should('be.visible')
      .and('contain', 'unavailable');

    // Checks hold prompt appears
    // Verifies hold is offered when book is unavailable
    cy.get('[data-testid="hold-prompt-1984"]').should('be.visible');
    
    // Checks borrow button is disabled for checked out book
    // Verifies the borrow button is visually there but not functional as the book is unavailable
    cy.get('[data-testid="borrow-disabled-1984"]').should('be.disabled');

    // Bob places a hold (clicks Yes)
    cy.get('#book-row-1984').within(() => {
      cy.get('[data-testid="hold-yes-1984"]').click();
    });

    // Checks hold placement success message appears and indicates position #1 in queue
    // Verifies hold system works for first user in FIFO queue
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Hold placed successfully')
      .and('contain', 'position #1');
      
    // Logout Bob
    cy.get('[data-testid="logout-button"]').click();

    // Login as Charlie and place another hold
    cy.login('charlie', 'pass789');
    
    // Checks URL contains '/library' for third user login
    // Ensures third user can access library system to test queue position
    cy.url().should('include', '/library');

    // Charlie attempts to borrow and gets hold option
    cy.get('[data-testid="borrow-1984"]').click();
    
    // Checks error message appears for third user
    // Verifies system prevents borrowing of checked out books
    cy.get('[data-testid="error-message"]')
      .should('be.visible')
      .and('contain', 'unavailable');

    // Checks hold prompt appears for third user
    // Verifies hold system works for all users
    cy.get('[data-testid="hold-prompt-1984"]').should('be.visible');
    
    // Checks borrow button is disabled for third user
    // Verifies the borrow button is visually there but not functional as the book is unavailable
    cy.get('[data-testid="borrow-disabled-1984"]').should('be.disabled');

    // Charlie places a hold (clicks Yes)
    cy.get('#book-row-1984').within(() => {
      cy.get('[data-testid="hold-yes-1984"]').click();
    });

    // Checks hold placement success message appears with queue position #2
    // Verifies FIFO queue tracking maintains correct order for second user
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Hold placed successfully')
      .and('contain', 'position #2');

    // Logout Charlie
    cy.get('[data-testid="logout-button"]').click();

    // Login as Alice to return the book
    cy.login('alice', 'pass123');
    
    // Checks URL contains '/library' for returning user
    // Ensures first user can return book to test hold notifications
    cy.url().should('include', '/library');

    // Alice returns the book
    cy.get('[data-testid="return-1984"]').click();
    
    // Checks success message appears after returning book
    // Verifies book return triggers hold queue processing
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book returned successfully');

    // Logout Alice
    cy.get('[data-testid="logout-button"]').click();

    // Login as Charlie (second in queue) -> should NOT see notification yet
    cy.login('charlie', 'pass789');
    
    // Checks URL contains '/library' for second queue user
    // Ensures second queue user can login to test notification timing
    cy.url().should('include', '/library');

    // Checks Charlie does NOT see notification
    // Verifies notifications are only sent to next person in queue
    cy.get('[data-testid="notification"]').should('not.exist');

    // Checks book shows as "On Hold" for Charlie
    // Verifies book status indicates it's reserved for someone else in queue
    cy.get('#book-row-1984').within(() => {
      cy.get('[data-testid="book-status"]').should('contain', 'On Hold');
    });

    // Logout Charlie
    cy.get('[data-testid="logout-button"]').click();

    // Login as Bob (first in queue) -> should see notification
    cy.login('bob', 'pass456');
    
    // Checks URL contains '/library' for first queue user
    // Ensures first queue user can login to receive notification
    cy.url().should('include', '/library');

    // Checks Bob sees notification that the book is available
    // Verifies notification system works for hold queue processing
    cy.get('[data-testid="notification"]')
      .should('be.visible')
      .and('contain', '1984');
      
    // Checks notification contains availability message
    // Verifies notification clearly indicates book is ready for borrowing
    cy.get('[data-testid="notification"]')
      .and('contain', 'is now available for you to borrow');

    // Checks book shows as "Available" for Bob
    // Verifies book status updates correctly for next holder
    cy.get('#book-row-1984').within(() => {
      cy.get('[data-testid="book-status"]').should('contain', 'Available');
    });

    // Bob borrows the book (now available to him)
    cy.get('[data-testid="borrow-1984"]').click();
    
    // Checks success message appears for Bob's borrow
    // Verifies hold queue allows next user to borrow when available
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book borrowed successfully');

    // Checks book appears in Bob's borrowed list
    // Verifies Bob successfully borrowed the reserved book
    cy.get('#borrowedBody').within(() => {
      cy.get('[data-testid="borrowed-book-title"]').should('contain', '1984');
    });

    // Logout Bob
    cy.get('[data-testid="logout-button"]').click();

    // Login as Charlie (second in queue) - should NOT see notification yet
    cy.login('charlie', 'pass789');
    
    // Checks URL contains '/library' for second queue user again
    // Ensures queue position logic works after Bob borrows
    cy.url().should('include', '/library');

    // Checks Charlie still does NOT see notification
    // Verifies notifications are only sent when book becomes available
    cy.get('[data-testid="notification"]').should('not.exist');

    // Checks book shows as "Checked Out" for Charlie
    // Verifies book remains unavailable while another person has it
    cy.get('#book-row-1984').within(() => {
      cy.get('[data-testid="book-status"]').should('contain', 'Checked Out');
    });

    // Logout Charlie
    cy.get('[data-testid="logout-button"]').click();

    // Login as Bob to return the book
    cy.login('bob', 'pass456');
    
    // Checks URL contains '/library' for returning holder
    // Ensures holder can return book to advance queue
    cy.url().should('include', '/library');

    // Bob returns the book
    cy.get('[data-testid="return-1984"]').click();
    
    // Checks success message appears after Bob returns book
    // Verifies book return which then triggers queue updates
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book returned successfully');

    // Logout Bob
    cy.get('[data-testid="logout-button"]').click();

    // Login as Charlie (now first in queue) - should see notification
    cy.login('charlie', 'pass789');
    
    // Checks URL contains '/library' for new first queue user
    // Ensures FIFO queue advancement works correctly
    cy.url().should('include', '/library');

    // Checks Charlie now sees notification that the book is available
    // Verifies FIFO queue advances properly when books are returned
    cy.get('[data-testid="notification"]')
      .should('be.visible')
      .and('contain', '1984');
      
    // Checks notification contains availability message for Charlie
    // Verifies notification system works for each queue position
    cy.get('[data-testid="notification"]')
      .and('contain', 'is now available for you to borrow');

    // Checks book shows as "Available" for Charlie
    // Verifies FIFO queue processing follows correct order
    cy.get('#book-row-1984').within(() => {
      cy.get('[data-testid="book-status"]').should('contain', 'Available');
    });

    // Charlie borrows the book
    cy.get('[data-testid="borrow-1984"]').click();
    
    // Checks success message appears for Charlie's borrow
    // Verifies final user in queue can successfully borrow book
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book borrowed successfully');

    // Checks book appears in Charlie's borrowed list
    // Verifies hold queue processing cycle completes successfully
    cy.get('#borrowedBody').within(() => {
      cy.get('[data-testid="borrowed-book-title"]').should('contain', '1984');
    });
  });

  it('Should handle borrowing limits and hold interactions correctly (borrowing_limit_and_hold_interactions)', () => {
    // Login as Alice and borrow 3 books to reach the borrowing limit
    cy.login('alice', 'pass123');
    
    // Checks URL contains '/library' for first user login
    // Verifies login redirect works to start borrowing limit scenario
    cy.url().should('include', '/library');

    // Alice borrows first book - "The Great Gatsby"
    cy.get('[data-testid="borrow-The Great Gatsby"]').click();
    
    // Checks success message appears after borrowing first book
    // Verifies user can successfully borrow within limit
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book borrowed successfully');

    // Checks borrowed count displays 1/3 after first borrow
    // Verifies borrowing counter tracks first book correctly
    cy.get('#borrowedCount').should('contain', '1/3');

    // Alice borrows second book - "To Kill a Mockingbird"
    cy.get('[data-testid="borrow-To Kill a Mockingbird"]').click();
    
    // Checks success message appears after borrowing second book
    // Verifies user can borrow multiple books within limit
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book borrowed successfully');

    // Checks borrowed count displays 2/3 after second borrow
    // Verifies borrowing counter tracks updates toward limit
    cy.get('#borrowedCount').should('contain', '2/3');

    // Alice borrows third book - "1984" to reach the limit
    cy.get('[data-testid="borrow-1984"]').click();
    
    // Checks success message appears after borrowing third book
    // Verifies user can borrow up to the maximum limit
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book borrowed successfully');

    // Checks borrowed count displays 3/3 (at borrowing limit)
    // Verifies user has reached maximum borrowing capacity
    cy.get('#borrowedCount').should('contain', '3/3');

    // Checks "The Great Gatsby" appears in borrowed list
    // Verifies first borrowed book is tracked in user's account
    cy.get('#borrowedBody').within(() => {
      cy.get('[data-testid="borrowed-book-title"]').should('contain', 'The Great Gatsby');
    });

    // Checks "To Kill a Mockingbird" appears in borrowed list
    // Verifies second borrowed book is tracked in user's account
    cy.get('#borrowedBody').within(() => {
      cy.get('[data-testid="borrowed-book-title"]').should('contain', 'To Kill a Mockingbird');
    });

    // Checks "1984" appears in borrowed list
    // Verifies third borrowed book is tracked in user's account
    cy.get('#borrowedBody').within(() => {
      cy.get('[data-testid="borrowed-book-title"]').should('contain', '1984');
    });

    // Alice attempts to borrow "Animal Farm" (should fail due to limit)
    cy.get('[data-testid="borrow-Animal Farm"]').click();

    // Checks error message appears when attempting to exceed borrowing limit
    // Verifies system enforces the 3-book borrowing limit
    cy.get('[data-testid="error-message"]')
      .should('be.visible')
      .and('contain', 'borrowing limit');

    // Checks hold prompt appears for "Animal Farm"
    // Verifies users can place holds even when at borrowing limit
    cy.get('#book-row-Animal-Farm').within(() => {
      cy.get('[data-testid="hold-prompt-Animal Farm"]').should('be.visible');
    });

    // Checks borrow button is disabled for "Animal Farm"
    // Verifies system prevents borrowing when at limit
    cy.get('#book-row-Animal-Farm').within(() => {
      cy.get('[data-testid="borrow-disabled-Animal Farm"]').should('be.disabled');
    });

    // Alice places a hold on "Animal Farm" despite being at limit
    cy.get('#book-row-Animal-Farm').within(() => {
      cy.get('[data-testid="hold-yes-Animal Farm"]').click();
    });

    // Checks success message appears after placing hold
    // Verifies holds can be placed regardless of borrowing limit
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Hold placed successfully');

    // Alice returns one book ("The Great Gatsby") to free up capacity
    cy.get('[data-testid="return-The Great Gatsby"]').click();
    
    // Checks success message appears after returning book
    // Verifies book return reduces borrowing count
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book returned successfully');

    // Checks borrowed count decreased to 2/3 after return
    // Verifies returning a book reduces the borrowing count
    cy.get('#borrowedCount').should('contain', '2/3');

    // Checks notification appears for "Animal Farm" that she had a hold on
    // Verifies notification is sent when held book is available after freeing up borrowing space
    cy.get('[data-testid="notification"]')
      .should('be.visible')
      .and('contain', 'Animal Farm')
      .and('contain', 'is now available for you to borrow');
    // Checks "Animal Farm" shows as Available for Alice
    // Verifies held book becomes borrowable when user has capacity
    cy.get('#book-row-Animal-Farm').within(() => {
      cy.get('[data-testid="book-status"]').should('contain', 'Available');
    });

    // Alice borrows "Animal Farm" (now has capacity and book is available)
    cy.get('[data-testid="borrow-Animal Farm"]').click();
    
    // Checks success message appears for borrowing "Animal Farm"
    // Verifies user can borrow previously held book when below limit
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book borrowed successfully');

    // Checks borrowed count increased to 3/3 again
    // Verifies borrowing cycle completes successfully
    cy.get('#borrowedCount').should('contain', '3/3');

    // Alice attempts to borrow "Pride and Prejudice" (should fail due to limit)
    cy.get('[data-testid="borrow-Pride and Prejudice"]').click();

    // Checks error message appears for borrowing limit reached
    // Verifies borrowing limit is always enforced
    cy.get('[data-testid="error-message"]')
      .should('be.visible')
      .and('contain', 'borrowing limit');

    // Checks hold prompt appears for "Pride and Prejudice"
    // Verifies hold option is available even when at limit
    cy.get('#book-row-Pride-and-Prejudice').within(() => {
      cy.get('[data-testid="hold-prompt-Pride and Prejudice"]').should('be.visible');
    });

    // Checks borrow button is disabled for "Pride and Prejudice"
    // Verifies system prevents borrowing when at limit
    cy.get('#book-row-Pride-and-Prejudice').within(() => {
      cy.get('[data-testid="borrow-disabled-Pride and Prejudice"]').should('be.disabled');
    });

    // Alice places a hold on "Pride and Prejudice"
    cy.get('#book-row-Pride-and-Prejudice').within(() => {
      cy.get('[data-testid="hold-yes-Pride and Prejudice"]').click();
    });

    // Checks success message appears after placing second hold
    // Verifies multiple holds can be placed while at borrowing limit
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Hold placed successfully');

    // Logout Alice
    cy.get('[data-testid="logout-button"]').click();

    // Login as Bob and borrow "Pride and Prejudice" to make it unavailable
    cy.login('bob', 'pass456');
    
    // Checks URL contains '/library' for second user login
    // Ensures second user can access system to test hold interactions
    cy.url().should('include', '/library');

    // Bob borrows "Pride and Prejudice"
    cy.get('[data-testid="borrow-Pride and Prejudice"]').click();
    
    // Checks success message appears for Bob's borrow
    // Verifies other users can borrow books that someone else has a hold on
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book borrowed successfully');

    // Logout Bob
    cy.get('[data-testid="logout-button"]').click();

    // Login as Alice again
    cy.login('alice', 'pass123');
    
    // Checks URL contains '/library' for returning user
    // Ensures user can return to test borrowing limit persistence
    cy.url().should('include', '/library');

    // Checks borrowed count remains at 3/3 after logout/login
    // Verifies borrowing limit state persists across user sessions
    cy.get('#borrowedCount').should('contain', '3/3');

    // Alice returns one book to drop below the limit
    cy.get('[data-testid="return-To Kill a Mockingbird"]').click();
    
    // Checks success message appears after returning second book
    // Verifies users can return books to free up borrowing capacity
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book returned successfully');

    // Checks borrowed count decreased to 2/3 after return
    // Verifies borrowing counter updates correctly after return
    cy.get('#borrowedCount').should('contain', '2/3');

    // Logout Alice
    cy.get('[data-testid="logout-button"]').click();

    // Login as Bob to return "Pride and Prejudice" (which Alice has a hold on)
    cy.login('bob', 'pass456');
    
    // Checks URL contains '/library' for returning holder
    // Ensures second user can return book to test hold queue
    cy.url().should('include', '/library');

    // Bob returns "Pride and Prejudice"
    cy.get('[data-testid="return-Pride and Prejudice"]').click();
    
    // Checks success message appears after Bob returns book
    // Verifies return triggers hold queue processing
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book returned successfully');

    // Logout Bob
    cy.get('[data-testid="logout-button"]').click();

    // Login as Alice - should see notification for the held book that's now available
    cy.login('alice', 'pass123');
    
    // Checks URL contains '/library' for notification testing
    // Ensures user can login to receive hold notifications
    cy.url().should('include', '/library');

      // Checks notification appears for "Pride and Prejudice"
      // Verifies notification is sent when held book becomes available and user has borrowing capacity
      cy.get('[data-testid="notification"]')
        .should('be.visible')
        .and('contain', 'Pride and Prejudice')
        .and('contain', 'is now available for you to borrow');
    // Checks "Pride and Prejudice" shows as Available for Alice
    // Verifies held books become available to next person in queue
    cy.get('#book-row-Pride-and-Prejudice').within(() => {
      cy.get('[data-testid="book-status"]').should('contain', 'Available');
    });

    // Alice borrows "Pride and Prejudice" (now below limit and book is available)
    cy.get('[data-testid="borrow-Pride and Prejudice"]').click();
    
    // Checks success message appears for borrowing held book
    // Verifies user can borrow previously held book when available
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Book borrowed successfully');

    // Checks borrowed count increased to 3/3 again
    // Verifies user reaches borrowing limit again after borrowing held book
    cy.get('#borrowedCount').should('contain', '3/3');

    // Checks "Pride and Prejudice" appears in Alice's borrowed list
    // Verifies hold-to-borrow cycle completes successfully
    cy.get('#borrowedBody').within(() => {
      cy.get('[data-testid="borrowed-book-title"]').should('contain', 'Pride and Prejudice');
    });

    // Checks notification disappears after borrowing book
    // Verifies UI properly clears notifications after action
    cy.get('[data-testid="notification"]').should('not.exist');

    // Alice attempts to borrow another book (should fail - back at limit)
    cy.get('[data-testid="borrow-The Hobbit"]').click();

    // Checks error message appears when attempting to exceed borrowing limit again
    // Verifies borrowing limit is always enforced
    cy.get('[data-testid="error-message"]')
      .should('be.visible')
      .and('contain', 'borrowing limit');
  });
  
});