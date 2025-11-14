Feature: Library Management System
  As a registered library user
  I want to log in to my account to borrow books, return them, and put books on hold, and be able to log out
  So that I can easily share books with other library users.

  Scenario: A1_scenario
    Given the library system is initialized with users and books

    # Alice borrows the book
    When user "alice" logs in
    And book "Lord of the Flies" appears as "Available" to user "alice"
    And user "alice" borrows book "Lord of the Flies"
    Then user "alice" is the current borrower of "Lord of the Flies"
    Then book "Lord of the Flies" is unavailable
    And user "alice" has 1 book borrowed

    # Bob cannot borrow while Alice has it
    When user "alice" logs out
    And user "bob" logs in
    Then book "Lord of the Flies" appears as "Checked Out" to user "bob"

    When user "bob" attempts to borrow book "Lord of the Flies"
    Then the borrow operation fails due to book being unavailable
    And user "bob" has 0 books borrowed

    # Alice returns and Bob can borrow
    When user "bob" logs out
    And user "alice" logs in
    And user "alice" returns book "Lord of the Flies"
    Then book "Lord of the Flies" is available
    And user "alice" has 0 books borrowed

    # Bob successfully borrows after return
    When user "alice" logs out
    And user "bob" logs in
    Then book "Lord of the Flies" appears as "Available" to user "bob"

    When user "bob" borrows book "Lord of the Flies"
    Then user "bob" is the current borrower of "Lord of the Flies"
    And user "bob" has 1 book borrowed
    And book "Lord of the Flies" appears as "Checked Out" to user "bob"


  Scenario: multiple_holds_queue_processing
    Given the library system is initialized with users and books

    # Alice borrows the book first
    When user "alice" logs in
    And user "alice" borrows book "1984"
    Then user "alice" is the current borrower of "1984"
    And user "alice" logs out

    # Bob places first hold first in queue
    When user "bob" logs in
    Then book "1984" appears as "Checked Out" to user "bob"
    When user "bob" attempts to borrow book "1984"
    Then the borrow operation fails due to book being unavailable

    When user "bob" places a hold on book "1984"
    Then user "bob" has a hold on book "1984"
    And the hold queue for "1984" has 1 user
    And the hold queue for "1984" contains users in order: "bob"
    And user "bob" logs out

    # Charlie places second hold in queue
    When user "charlie" logs in
    Then book "1984" appears as "Checked Out" to user "charlie"
    When user "charlie" attempts to borrow book "1984"
    Then the borrow operation fails due to book being unavailable

    When user "charlie" places a hold on book "1984"
    Then user "charlie" has a hold on book "1984"
    And the hold queue for "1984" has 2 users
    And the hold queue for "1984" contains users in order: "bob, charlie"
    And user "charlie" logs out

    # Alice returns book -> Bob (first in queue) gets notification
    When user "alice" logs in
    And user "alice" returns book "1984"
    Then book "1984" appears as "On Hold" to user "alice"
    And user "bob" has a notification for book "1984"
    And user "charlie" does not have a notification for book "1984"
    And user "alice" logs out

    # Charlie tries to borrow the book (cannot as he is 2nd in line)
    When user "charlie" logs in
    And user "charlie" attempts to borrow book "1984"
    Then the borrow operation fails due to user already having a hold
    And user "charlie" logs out

    # Bob borrows the reserved book
    When user "bob" logs in
    Then user "bob" has a notification for book "1984"
    And book "1984" appears as "Available" to user "bob"

    When user "bob" borrows book "1984"
    Then user "bob" is the current borrower of "1984"
    And user "bob" no longer has a hold on book "1984"
    And the hold queue for "1984" has 1 user
    And the hold queue for "1984" contains users in order: "charlie"
    And user "bob" logs out

    # Verify Charlie is now next in queue (but no notification yet since book is checked out)
    When user "charlie" logs in
    Then user "charlie" does not have a notification for book "1984"
    And the hold queue for "1984" has 1 user
    And user "charlie" is next in line for book "1984"
    And user "charlie" logs out

    # Bob returns book -> Charlie gets notification
    When user "bob" logs in
    And user "bob" returns book "1984"
    Then book "1984" appears as "On Hold" to user "bob"
    And book "1984" appears as "On Hold" to user "alice"
    And user "charlie" has a notification for book "1984"
    And user "bob" logs out

    # Charlie can now borrow the book
    When user "charlie" logs in
    Then book "1984" appears as "Available" to user "charlie"

    When user "charlie" borrows book "1984"
    Then user "charlie" is the current borrower of "1984"
    And the hold queue for "1984" has 0 users


  Scenario: borrowing_limit_and_hold_interactions
    Given the library system is initialized with users and books

  # Alice reaches borrowing limit
    When user "alice" logs in
    And user "alice" borrows book "The Great Gatsby"
    And user "alice" borrows book "To Kill a Mockingbird"
    And user "alice" borrows book "Animal Farm"
    Then user "alice" has 3 books borrowed
    And user "alice" is at borrowing limit

    # Alice tries to borrow fourth book (should fail)
    When user "alice" attempts to borrow book "Pride and Prejudice"
    Then the borrow operation fails due to borrowing limit
    And user "alice" has 3 books borrowed

  # Alice can still place holds at borrowing limit
    When user "alice" places a hold on book "Pride and Prejudice"
    Then user "alice" has a hold on book "Pride and Prejudice"
    And the hold queue for "Pride and Prejudice" has 1 users
    And user "alice" logs out

  # Bob borrows the book Alice has on hold
    When user "bob" logs in
    And user "bob" borrows book "Pride and Prejudice"
    Then user "bob" is the current borrower of "Pride and Prejudice"
    And user "bob" logs out

  # Bob returns the book while Alice is STILL at borrowing limit
    When user "bob" logs in
    And user "bob" returns book "Pride and Prejudice"
    Then book "Pride and Prejudice" appears as "On Hold" to user "bob"
    And user "bob" logs out

  # Alice gets notification even though she's STILL at borrowing limit
    When user "alice" logs in
    # Notification regardless of capacity
    Then user "alice" has a notification for book "Pride and Prejudice"
    And book "Pride and Prejudice" appears as "Available" to user "alice"
     # Still at limit
    And user "alice" has 3 books borrowed
    And user "alice" is at borrowing limit

  # Alice cannot borrow due to limit, but keeps notification
    When user "alice" attempts to borrow book "Pride and Prejudice"
    Then the borrow operation fails due to borrowing limit
    And user "alice" has 3 books borrowed
    And user "alice" has a notification for book "Pride and Prejudice"

  # Alice returns a book to free up capacity
    When user "alice" returns book "The Great Gatsby"
    Then user "alice" has 2 books borrowed
    And user "alice" is not at borrowing limit

  # Now Alice can borrow her held book
    When user "alice" borrows book "Pride and Prejudice"
    Then user "alice" is the current borrower of "Pride and Prejudice"
    And user "alice" has 3 books borrowed
    And user "alice" no longer has a hold on book "Pride and Prejudice"


  Scenario Outline: no_books_borrowed_scenario
    Given the library system is initialized with users and books
    When user "<username>" logs in
    And user "<username>" attempts to return
    Then user "<username>" cannot proceed with return due to no borrowed books
    And user "<username>" has 0 books borrowed
    And all books show as available when none are borrowed

    Examples:
      | username |
      | alice    |
      | bob      |
      | charlie  |
