# Library Management System

## Overview

This project is a web-based **Library Management System** built using Express.js. The application supports multiple users and manages books, borrowing, returns, holds, notifications, and borrowing limits. It also keeps track of book availability and the order of users waiting for unavailable books.

The project includes Cypress end-to-end tests that interact with the application through the web interface, simulating how a real user would use the system.

## Main Features

* **User Login and Logout** – Users can log in using their username and password.
* **View Books** – Users can view the available books and their current status.
* **Borrow Books** – Users can borrow available books through the web interface.
* **Return Books** – Users can return books they have borrowed.
* **Borrowing Limit** – Users are limited to a maximum of 3 borrowed books.
* **Place Holds** – Users can place a hold on books that are currently unavailable.
* **Hold Queue** – Holds are processed in FIFO order when a book becomes available.
* **Notifications** – Users receive notifications when a held book becomes available for them.
* **Book Status** – The interface displays whether books are available, checked out, or reserved.
* **Feedback Messages** – The application displays success and error messages for user actions.

## Setup
Install the dependencies:

```bash
npm install
```

## Running the Application

Start the server:

```bash
npm start
```

Open the application at:

```text
http://localhost:3000
```

## Running Cypress Tests
Run all tests in headless mode:

```bash
npm run cypress:run
