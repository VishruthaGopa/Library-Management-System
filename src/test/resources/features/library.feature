Feature: Library Management System
  As a library user
  I want to manage book borrowing, returns, and placing holds on books
  So that I can share resources

  Scenario: A1_scenario
    Given the library system is initialized with users and books

    When user "alice" logs in
    And book "The Great Gatsby" appears as Available to user "alice"
    And user "alice" borrows book "The Great Gatsby"
    Then user "alice" is the current borrower of "The Great Gatsby"
    And user "alice" has 1 book borrowed

    When user "alice" logs out
    And user "bob" logs in
    Then book "The Great Gatsby" appears as Checked Out to user "bob"

    When user "bob" attempts to borrow book "The Great Gatsby"
    Then the borrow operation fails due to book being unavailable
    And user "bob" has 0 books borrowed

    When user "bob" logs out
    And user "alice" logs in
    And user "alice" returns book "The Great Gatsby"
    Then book "The Great Gatsby" is available
    And user "alice" has 0 books borrowed

    When user "alice" logs out
    And user "bob" logs in
    Then book "The Great Gatsby" appears as Available to user "bob"

    When user "bob" borrows book "The Great Gatsby"
    Then user "bob" is the current borrower of "The Great Gatsby"
    And user "bob" has 1 book borrowed
    And book "The Great Gatsby" appears as Checked Out to user "bob"


#Feature: Calculator Operations
#  As a user
#  I want to perform basic arithmetic operations
#  So that I can calculate values
#
#  Scenario: Add two numbers
#    Given I have a calculator
#    When I add 5 and 3
#    Then the result should be 8
#
#  Scenario: Subtract two numbers
#    Given I have a calculator
#    When I subtract 3 from 10
#    Then the result should be 7
#
#  Scenario Outline: Multiple additions
#    Given I have a calculator
#    When I add <num1> and <num2>
#    Then the result should be <expected>
#
#    Examples:
#      | num1 | num2 | expected |
#      | 1    | 1    | 2        |
#      | 10   | 20   | 30       |
#      | -5   | 5    | 0        |
#      | 100  | 200  | 300      |
#
#  Scenario Outline: Multiple subtractions
#    Given I have a calculator
#    When I subtract <num2> from <num1>
#    Then the result should be <expected>
#
#    Examples:
#      | num1 | num2 | expected |
#      | 10   | 5    | 5        |
#      | 20   | 8    | 12       |
#      | 0    | 0    | 0        |
#      | 5    | 10   | -5       |
