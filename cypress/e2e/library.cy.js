// cypress/e2e/library.cy.js

describe('Library Book Management', () => {

    beforeEach(() => {
        // Reset the library to initial state so that each test starts with a clean slate
        cy.request('POST', 'http://localhost:3000/api/reset');
        cy.visit('http://localhost:3000');
    });

    it.skip('should allow one user to borrow a book, making it unavailable to others, then available again after return (A1_scenario)', () => {
        // Login as Alice
        cy.login('alice', "pass123");// custom command

        // Verify we navigated to the library page after login
        // This confirms the login redirected to the correct page
        cy.url().should('include', '/library');

        // Verify Alice is logged in
        // This confirms successful authentication and session establishment
        cy.get('[data-testid="welcome-message"]')
          .should('be.visible')
          .and('contain', 'Welcome back')
          .and('contain', 'alice');

        // Verify "The Great Gatsby" is available
        // This checks the initial state before borrowing
        cy.get('#book-row-The-Great-Gatsby').within(() => {
          cy.get('[data-testid="book-status"]').should('contain', 'Available');
        });

        // Alice borrows "The Great Gatsby"
        cy.get('[data-testid="borrow-The Great Gatsby"]').click();

        // Verify success message appears
        // This confirms the borrow operation was successful from the user's perspective
        cy.get('[data-testid="success-message"]')
          .should('be.visible')
          .and('contain', 'Book borrowed successfully');

        // Verify the book now shows as "Checked Out" in the catalogue
        // This demonstrates the book status changed after borrowing
        cy.get('#book-row-The-Great-Gatsby').within(() => {
          cy.get('[data-testid="book-status"]').should('contain', 'Checked Out');
        });

        // Verify the book appears in Alice's borrowed books section
        // This confirms the book is associated with Alice's account
        cy.get('#borrowedBody').within(() => {
          cy.get('[data-testid="borrowed-book-title"]').should('contain', 'The Great Gatsby');
          cy.get('[data-testid="book-due-date"]').should('exist');
        });

        // Verify borrowed count increased to 1/3
        // This checks that the borrowing limit counter updated correctly
        cy.get('#borrowedCount').should('contain', '1/3');

        // Logout Alice
        cy.get('[data-testid="logout-button"]').click();

        // Login as Bob
        cy.login('bob', "pass456");

        // Verify we navigated to the library page after login
        // This confirms Bob's login redirected to the correct page
        cy.url().should('include', '/library');

        // Verify Bob is logged in
        // This confirms successful authentication and session establishment
        cy.get('[data-testid="welcome-message"]')
          .should('be.visible')
          .and('contain', 'Welcome back')
          .and('contain', 'bob');


        // Verify Bob cannot borrow "The Great Gatsby" (it should show as Checked Out)
        // This demonstrates that only one user can have a book at a time
        cy.get('#book-row-The-Great-Gatsby').within(() => {
          cy.get('[data-testid="book-status"]').should('contain', 'Checked Out');
        });

        // Bob attempts to borrow the unavailable book
        cy.get('[data-testid="borrow-The Great Gatsby"]').click();

        // Verify error message appears
        // This shows the system prevents borrowing of unavailable books
        cy.get('[data-testid="error-message"]')
          .should('be.visible')
          .and('contain', 'unavailable');

        // Verify hold option appears in the book's action column
        // This confirms users are offered to place holds on unavailable books
        cy.get('#book-row-The-Great-Gatsby').within(() => {
          cy.get('[data-testid="hold-prompt-The Great Gatsby"]').should('be.visible');

          // Verify the borrow button is disabled
          // This shows the button is visually present but not functional
          cy.get('[data-testid="borrow-disabled-The Great Gatsby"]').should('be.disabled');

          // Bob clicks No to decline the hold
          // This tests the user can decline placing a hold
          cy.get('[data-testid="hold-no-The Great Gatsby"]').click();
        });

        // Verify the place hold offer disappears
        cy.get('#book-row-The-Great-Gatsby').within(() => {
          cy.get('[data-testid="hold-prompt-The Great Gatsby"]').should('not.exist');
        });

        // Logout Bob
        cy.get('[data-testid="logout-button"]').click();

        // Login back as Alice
        cy.login('alice', "pass123");

        // Verify we navigated to the library page after login
        // This confirms Alice's re-login redirected to the correct page
        cy.url().should('include', '/library');

        // Verify Alice is logged in
        // This confirms successful authentication and session establishment
        cy.get('[data-testid="welcome-message"]')
          .should('be.visible')
          .and('contain', 'Welcome back')
          .and('contain', 'alice');

        // Alice returns "The Great Gatsby"
        cy.get('[data-testid="return-The Great Gatsby"]').click();

        // Verify return success message
        // This confirms the return operation completed successfully
        cy.get('[data-testid="success-message"]')
          .should('be.visible')
          .and('contain', 'Book returned successfully');

        // Verify the book is now Available again in the catalogue
        // This demonstrates the book became available after return
        cy.get('#book-row-The-Great-Gatsby').within(() => {
          cy.get('[data-testid="book-status"]').should('contain', 'Available');
        });

        // Verify the "No books currently borrowed" message is visible
        // This confirms Alice has no borrowed books after returning
        cy.get('#noBooksMessage').should('be.visible').and('contain', 'No books currently borrowed');

        // Verify the borrowed table is hidden
        // This validates the UI properly hides the table when no books are borrowed
        cy.get('#borrowedTable').should('have.class', 'hidden');

        // Verify borrowed count decreased to 0/3
        // This checks the borrowing limit counter updated after return
        cy.get('#borrowedCount').should('contain', '0/3');

        // Logout Alice
        cy.get('[data-testid="logout-button"]').click();

        // Login as Bob again
        cy.login('bob', "pass456");

        // Verify we navigated to the library page after login
        // This confirms Bob's second login redirected to the correct page
        cy.url().should('include', '/library');

        // Verify Bob is logged in
        // This confirms successful authentication and session establishment
        cy.get('[data-testid="welcome-message"]')
          .should('be.visible')
          .and('contain', 'Welcome back')
          .and('contain', 'bob');

        // Verify Bob can now see "The Great Gatsby" as Available
        // This confirms the book is available to other users after return
        cy.get('#book-row-The-Great-Gatsby').within(() => {
          cy.get('[data-testid="book-status"]').should('contain', 'Available');
        });

        // Bob successfully borrows the book
        cy.get('[data-testid="borrow-The Great Gatsby"]').click();

        // Verify Bob's success message
        // This confirms Bob can borrow the book after Alice returned it
        cy.get('[data-testid="success-message"]')
          .should('be.visible')
          .and('contain', 'Book borrowed successfully');

        // Verify the book appears in Bob's borrowed books section
        // This validates the complete cycle
        cy.get('#borrowedBody').within(() => {
          cy.get('[data-testid="borrowed-book-title"]').should('contain', 'The Great Gatsby');
          cy.get('[data-testid="book-due-date"]').should('exist');
        });

        // Verify Bob's borrowed count is 1/3
        // This confirms the borrowing counter is tracking Bob's loans correctly
        cy.get('#borrowedCount').should('contain', '1/3');
    });

    it.skip('should process multiple holds in FIFO order with proper notifications (multiple_holds_queue_processing)', () => {
      // Login as Alice and borrow "1984" to make it unavailable
      cy.login('alice', 'pass123');
      cy.url().should('include', '/library');

      // Alice borrows the book to make it unavailable
      cy.get('[data-testid="borrow-1984"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book borrowed successfully');

      //
      cy.get('#borrowedBody').within(() => {
        cy.get('[data-testid="borrowed-book-title"]').should('contain', '1984');
      });

      // Logout Alice
      cy.get('[data-testid="logout-button"]').click();

      // Login as Bob and place a hold on the unavailable book
      cy.login('bob', 'pass456');
      cy.url().should('include', '/library');

      // Verify book is checked out to Bob
      cy.get('#book-row-1984').within(() => {
        cy.get('[data-testid="book-status"]').should('contain', 'Checked Out');
      });

      // Bob attempts to borrow and gets hold option
      cy.get('[data-testid="borrow-1984"]').click();
      cy.get('[data-testid="error-message"]')
        .should('be.visible')
        .and('contain', 'unavailable');


      cy.get('[data-testid="hold-prompt-1984"]').should('be.visible');
      cy.get('[data-testid="borrow-disabled-1984"]').should('be.disabled');

      // Bob places a hold (clicks Yes)
      cy.get('#book-row-1984').within(() => {
        cy.get('[data-testid="hold-yes-1984"]').click();
      });

      // Verify hold placement success message
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Hold placed successfully')
        .and('contain', 'position #1'); // Should be first in queue

      // Logout Bob
      cy.get('[data-testid="logout-button"]').click();

      // Login as Charlie and place another hold
      cy.login('charlie', 'pass789');
      cy.url().should('include', '/library');

      // Charlie attempts to borrow and gets hold option
      cy.get('[data-testid="borrow-1984"]').click();
      cy.get('[data-testid="error-message"]')
        .should('be.visible')
        .and('contain', 'unavailable');

      cy.get('[data-testid="hold-prompt-1984"]').should('be.visible');
      cy.get('[data-testid="borrow-disabled-1984"]').should('be.disabled');

      // Charlie places a hold (clicks Yes)
      cy.get('#book-row-1984').within(() => {
        cy.get('[data-testid="hold-yes-1984"]').click();
      });

      // Verify hold placement success message with position #2
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Hold placed successfully')
        .and('contain', 'position #2'); // Should be second in queue

      // Logout Charlie
      cy.get('[data-testid="logout-button"]').click();

      // Login as Alice to return the book
      cy.login('alice', 'pass123');
      cy.url().should('include', '/library');

      // Alice returns the book
      cy.get('[data-testid="return-1984"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book returned successfully');

      // Logout Alice
      cy.get('[data-testid="logout-button"]').click();

      //First check that Charlie does NOT get notification
      // Login as Charlie (second in queue) -> should NOT see notification yet
      cy.login('charlie', 'pass789');
      cy.url().should('include', '/library');

      // Verify Charlie does NOT see notification (Bob is first in queue)
      // This confirms notifications are only sent to the next person in queue
      cy.get('[data-testid="notification"]').should('not.exist');

      // Verify book shows as On Hold for Charlie (because it's reserved for Bob)
      // This demonstrates the book remains unavailable to others in the queue
      cy.get('#book-row-1984').within(() => {
        cy.get('[data-testid="book-status"]').should('contain', 'On Hold');
      });

      // Logout Charlie
      cy.get('[data-testid="logout-button"]').click();

      // NOW check that Bob DOES get notification
      // Login as Bob (first in queue) -> should see notification
      cy.login('bob', 'pass456');
      cy.url().should('include', '/library');

      // Verify Bob sees notification that the book is available
      // This confirms the notification system works for hold queue processing
      cy.get('[data-testid="notification"]')
        .should('be.visible')
        .and('contain', '1984')
        .and('contain', 'is now available for you to borrow');

      // Verify book shows as Available for Bob (next in queue)
      // This demonstrates the book status updates correctly for the next holder
      cy.get('#book-row-1984').within(() => {
        cy.get('[data-testid="book-status"]').should('contain', 'Available');
      });

      // Bob borrows the book (now available to him)
      cy.get('[data-testid="borrow-1984"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book borrowed successfully');

      // Verify book appears in Bob's borrowed list
      // This confirms Bob successfully borrowed the reserved book
      cy.get('#borrowedBody').within(() => {
        cy.get('[data-testid="borrowed-book-title"]').should('contain', '1984');
      });

      // Logout Bob
      cy.get('[data-testid="logout-button"]').click();

      // Login as Charlie (second in queue) - should NOT see notification yet (book still checked out)
      cy.login('charlie', 'pass789');
      cy.url().should('include', '/library');

      // Verify Charlie still does NOT see notification (book is still checked out by Bob)
      // This confirms notifications are only sent when the book becomes available
      cy.get('[data-testid="notification"]').should('not.exist');

      // Verify book shows as Checked Out for Charlie
      // This demonstrates the book remains unavailable while Bob has it
      cy.get('#book-row-1984').within(() => {
        cy.get('[data-testid="book-status"]').should('contain', 'Checked Out');
      });

      // Logout Charlie
      cy.get('[data-testid="logout-button"]').click();

      // Login as Bob to return the book
      cy.login('bob', 'pass456');
      cy.url().should('include', '/library');

      // Bob returns the book
      cy.get('[data-testid="return-1984"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book returned successfully');

      // Logout Bob
      cy.get('[data-testid="logout-button"]').click();

      // Login as Charlie (now first in queue) - should see notification
      cy.login('charlie', 'pass789');
      cy.url().should('include', '/library');

      // Verify Charlie now sees notification that the book is available
      // This confirms the queue advances properly when books are returned
      cy.get('[data-testid="notification"]')
        .should('be.visible')
        .and('contain', '1984')
        .and('contain', 'is now available for you to borrow');

      // Verify book shows as Available for Charlie
      // This demonstrates the queue processing follows FIFO order correctly
      cy.get('#book-row-1984').within(() => {
        cy.get('[data-testid="book-status"]').should('contain', 'Available');
      });

      // Charlie borrows the book
      cy.get('[data-testid="borrow-1984"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book borrowed successfully');

      // Verify book appears in Charlie's borrowed list
      // This completes the hold queue processing cycle
      cy.get('#borrowedBody').within(() => {
        cy.get('[data-testid="borrowed-book-title"]').should('contain', '1984');
      });

    });

    it('should handle borrowing limits and hold interactions correctly (borrowing_limit_and_hold_interactions)', () => {
      // Login as Alice and borrow 3 books to reach the borrowing limit
      cy.login('alice', 'pass123');
      cy.url().should('include', '/library');

      // Alice borrows first book - "The Great Gatsby"
      cy.get('[data-testid="borrow-The Great Gatsby"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book borrowed successfully');

      // Verify borrowed count is 1/3
      // This confirms the borrowing counter is tracking correctly
      cy.get('#borrowedCount').should('contain', '1/3');

      // Alice borrows second book - "To Kill a Mockingbird"
      cy.get('[data-testid="borrow-To Kill a Mockingbird"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book borrowed successfully');

      // Verify borrowed count is 2/3
      // This shows progression toward the borrowing limit
      cy.get('#borrowedCount').should('contain', '2/3');

      // Alice borrows third book - "1984" to reach the limit
      cy.get('[data-testid="borrow-1984"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book borrowed successfully');

      // Verify borrowed count is 3/3 (at borrowing limit)
      // This confirms Alice has reached the maximum borrowing capacity
      cy.get('#borrowedCount').should('contain', '3/3');

      // Verify all three books appear in Alice's borrowed list
      // This validates the UI reflects all borrowed books
      cy.get('#borrowedBody').within(() => {
        cy.get('[data-testid="borrowed-book-title"]').should('contain', 'The Great Gatsby');
        cy.get('[data-testid="borrowed-book-title"]').should('contain', 'To Kill a Mockingbird');
        cy.get('[data-testid="borrowed-book-title"]').should('contain', '1984');
      });

      // Alice attempts to borrow "Animal Farm" (should fail due to limit)
      cy.get('[data-testid="borrow-Animal Farm"]').click();

      // Verify error message for borrowing limit reached
      // This demonstrates the system enforces the 3-book limit
      cy.get('[data-testid="error-message"]')
        .should('be.visible')
        .and('contain', 'borrowing limit');

      // Verify hold option appears for "Animal Farm"
      // This shows users can place holds even when at borrowing limit
      cy.get('#book-row-Animal-Farm').within(() => {
        cy.get('[data-testid="hold-prompt-Animal Farm"]').should('be.visible');
        cy.get('[data-testid="borrow-disabled-Animal Farm"]').should('be.disabled');
      });

      // Alice places a hold on "Animal Farm" despite being at limit
      cy.get('#book-row-Animal-Farm').within(() => {
        cy.get('[data-testid="hold-yes-Animal Farm"]').click();
      });

      // Verify hold placement success message
      // This confirms holds can be placed regardless of borrowing limit
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Hold placed successfully');

      // Alice returns one book ("The Great Gatsby") to free up capacity
      cy.get('[data-testid="return-The Great Gatsby"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book returned successfully');

      // Verify borrowed count decreased to 2/3
      // This confirms returning a book reduces the borrowing count
      cy.get('#borrowedCount').should('contain', '2/3');

      // Verify Alice gets notification for "Animal Farm" that she had a hold on
      // This demonstrates that when capacity frees up, held books become available for borrowing
      cy.get('[data-testid="notification"]')
        .should('be.visible')
        .and('contain', 'Animal Farm')
        .and('contain', 'is now available for you to borrow');

      // Verify "Animal Farm" shows as Available for Alice
      // This shows the held book is now borrowable since she has capacity
      cy.get('#book-row-Animal-Farm').within(() => {
        cy.get('[data-testid="book-status"]').should('contain', 'Available');
      });

      // Alice borrows "Animal Farm" (now has capacity and book is available)
      cy.get('[data-testid="borrow-Animal Farm"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book borrowed successfully');

      // Verify borrowed count increased to 3/3 again
      // This confirms the borrowing cycle completes successfully
      cy.get('#borrowedCount').should('contain', '3/3');

      // Alice places a hold on "Pride and Prejudice" despite being at limit again
      cy.get('[data-testid="borrow-Pride and Prejudice"]').click();
      cy.get('[data-testid="error-message"]')
        .should('be.visible')
        .and('contain', 'borrowing limit');

      cy.get('#book-row-Pride-and-Prejudice').within(() => {
        cy.get('[data-testid="hold-prompt-Pride and Prejudice"]').should('be.visible');
        cy.get('[data-testid="borrow-disabled-Pride and Prejudice"]').should('be.disabled');
        cy.get('[data-testid="hold-yes-Pride and Prejudice"]').click();
      });

      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Hold placed successfully');

      // Logout Alice
      cy.get('[data-testid="logout-button"]').click();

      // Login as Bob and borrow "Pride and Prejudice" to make it unavailable
      cy.login('bob', 'pass456');
      cy.url().should('include', '/library');

      // Bob borrows "Pride and Prejudice"
      cy.get('[data-testid="borrow-Pride and Prejudice"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book borrowed successfully');

      // Logout Bob
      cy.get('[data-testid="logout-button"]').click();

      // Login as Alice again
      cy.login('alice', 'pass123');
      cy.url().should('include', '/library');

      // Verify Alice still has 3/3 books borrowed
      // This confirms the borrowing limit state persists across sessions
      cy.get('#borrowedCount').should('contain', '3/3');

      // Alice returns one book to drop below the limit
      cy.get('[data-testid="return-To Kill a Mockingbird"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book returned successfully');

      // Verify borrowed count decreased to 2/3
      cy.get('#borrowedCount').should('contain', '2/3');

      // Logout Alice
      cy.get('[data-testid="logout-button"]').click();

      // Login as Bob to return "Pride and Prejudice" (which Alice has a hold on)
      cy.login('bob', 'pass456');
      cy.url().should('include', '/library');

      // Bob returns "Pride and Prejudice"
      cy.get('[data-testid="return-Pride and Prejudice"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book returned successfully');

      // Logout Bob
      cy.get('[data-testid="logout-button"]').click();

      // Login as Alice - should see notification for the held book that's now available
      cy.login('alice', 'pass123');
      cy.url().should('include', '/library');

      // Verify Alice sees notification for "Pride and Prejudice"
      // This confirms the notification system works when held books become available
      cy.get('[data-testid="notification"]')
        .should('be.visible')
        .and('contain', 'Pride and Prejudice')
        .and('contain', 'is now available for you to borrow');

      // Verify "Pride and Prejudice" shows as Available for Alice
      // This demonstrates held books become available to the next person in queue
      cy.get('#book-row-Pride-and-Prejudice').within(() => {
        cy.get('[data-testid="book-status"]').should('contain', 'Available');
      });

      // Alice borrows "Pride and Prejudice" (now below limit and book is available)
      cy.get('[data-testid="borrow-Pride and Prejudice"]').click();
      cy.get('[data-testid="success-message"]')
        .should('be.visible')
        .and('contain', 'Book borrowed successfully');

      // Verify borrowed count increased to 3/3 again
      // This confirms Alice can borrow again after dropping below the limit
      cy.get('#borrowedCount').should('contain', '3/3');

      // Verify "Pride and Prejudice" appears in Alice's borrowed list
      // This completes the hold-to-borrow cycle while managing borrowing limits
      cy.get('#borrowedBody').within(() => {
        cy.get('[data-testid="borrowed-book-title"]').should('contain', 'Pride and Prejudice');
      });

      // Verify the hold notification disappears after borrowing
      // This confirms the UI properly clears notifications after action
      cy.get('[data-testid="notification"]').should('not.exist');

      // Alice attempts to borrow another book (should fail - back at limit)
      cy.get('[data-testid="borrow-The Hobbit"]').click();

      // Verify error message for borrowing limit reached again
      // This demonstrates the borrowing limit is consistently enforced
      cy.get('[data-testid="error-message"]')
        .should('be.visible')
        .and('contain', 'borrowing limit');
    });
});