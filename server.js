// server.js - Library Management System
const express = require('express');
const app = express();
const path = require('path');
const PORT = 3000;

// Middleware
app.use(express.json());
app.use(express.static('public'));

// ===== Data Models =====

class Book {
    constructor(title, author) {
        this.title = title;
        this.author = author;
        this.status = 'Available';
        this.dueDate = null;
        this.currentBorrower = null;
        this.holdQueue = [];
    }

    addHold(username) {
        if (!this.holdQueue.includes(username)) {
            this.holdQueue.push(username);
        }
    }

    removeHold(username) {
        const index = this.holdQueue.indexOf(username);
        if (index > -1) {
            this.holdQueue.splice(index, 1);
        }
    }

    getNextHolder() {
        return this.holdQueue.length > 0 ? this.holdQueue[0] : null;
    }

    hasHold(username) {
        return this.holdQueue.includes(username);
    }

    calculateDueDate() {
        const date = new Date();
        date.setDate(date.getDate() + 14);
        return date.toISOString().split('T')[0];
    }

    borrowBook(username) {
        this.currentBorrower = username;
        this.dueDate = this.calculateDueDate();
        this.status = 'Checked Out';
    }

    hasHolds() {
        return this.holdQueue.length > 0;
    }
}

class User {
    constructor(username, password) {
        this.username = username;
        this.password = password;
        this.borrowedBooks = [];
    }

    borrowBook(bookTitle) {
        if (!this.borrowedBooks.includes(bookTitle)) {
            this.borrowedBooks.push(bookTitle);
        }
    }

    returnBook(bookTitle) {
        const index = this.borrowedBooks.indexOf(bookTitle);
        if (index > -1) {
            this.borrowedBooks.splice(index, 1);
        }
    }

    getBorrowedBooksCount() {
        return this.borrowedBooks.length;
    }
}

// ===== In-Memory Data Store =====

let currentUser = null;
let users = [];
let catalogue = [];

function initializeLibrary() {
    // Initialize users
    users = [
        new User('alice', 'pass123'),
        new User('bob', 'pass456'),
        new User('charlie', 'pass789')
    ];

    // Initialize books
    catalogue = [
        new Book('The Great Gatsby', 'F. Scott Fitzgerald'),
        new Book('To Kill a Mockingbird', 'Harper Lee'),
        new Book('1984', 'George Orwell'),
        new Book('Pride and Prejudice', 'Jane Austen'),
        new Book('The Hobbit', 'J.R.R. Tolkien'),
        new Book('Harry Potter', 'J.K. Rowling'),
        new Book('The Catcher in the Rye', 'J.D. Salinger'),
        new Book('Animal Farm', 'George Orwell'),
        new Book('Lord of the Flies', 'William Golding'),
        new Book('Jane Eyre', 'Charlotte Bronte'),
        new Book('Wuthering Heights', 'Emily Bronte'),
        new Book('Moby Dick', 'Herman Melville'),
        new Book('The Odyssey', 'Homer'),
        new Book('Hamlet', 'William Shakespeare'),
        new Book('War and Peace', 'Leo Tolstoy'),
        new Book('The Divine Comedy', 'Dante Alighieri'),
        new Book('Crime and Punishment', 'Fyodor Dostoevsky'),
        new Book('Don Quixote', 'Miguel de Cervantes'),
        new Book('The Iliad', 'Homer'),
        new Book('Ulysses', 'James Joyce')
    ];
}

// Initialize on server start
initializeLibrary();

// ===== Business Logic Functions =====

function findUserByUsername(username) {
    return users.find(u => u.username === username);
}

function findUserByCredentials(username, password) {
    return users.find(u => u.username === username && u.password === password);
}

function findBookByTitle(title) {
    return catalogue.find(b => b.title === title);
}

function checkBookAvailability(username, bookTitle) {
    const user = findUserByUsername(username);
    const book = findBookByTitle(bookTitle);

    if (!user) return 'USER_NOT_FOUND';
    if (!book) return 'BOOK_NOT_FOUND';

    // User already has this book checked out
    if (book.status === 'Checked Out' && book.currentBorrower === username) {
        return 'ALREADY_HAS_BOOK';
    }

    // Book is On Hold but user is next holder
    if (book.status === 'On Hold' && book.currentBorrower === null && book.getNextHolder() === username) {
        if (user.getBorrowedBooksCount() >= 3) {
            return 'AT_BORROWING_LIMIT';
        }
        return 'CAN_BORROW';
    }

    // User already has a hold on this book BUT is not next holder
    if (book.hasHold(username) && book.getNextHolder() !== username) {
        return 'ALREADY_HAS_HOLD';
    }

    // Book is unavailable
    if ((book.status === 'Checked Out' || book.status === 'On Hold') && !book.hasHold(username)) {
        return 'BOOK_UNAVAILABLE';
    }

    // Book is available but user is at limit
    if (book.status === 'Available' && user.getBorrowedBooksCount() >= 3) {
        return 'AT_BORROWING_LIMIT';
    }

    return 'CAN_BORROW';
}

function borrowBook(username, bookTitle) {
    const availability = checkBookAvailability(username, bookTitle);
    if (availability !== 'CAN_BORROW') {
        return availability;
    }

    const user = findUserByUsername(username);
    const book = findBookByTitle(bookTitle);

    user.borrowBook(bookTitle);
    book.borrowBook(username);

    // Remove hold if user had one
    if (book.hasHold(username)) {
        book.removeHold(username);
    }

    return 'SUCCESS';
}

function returnBook(username, bookTitle) {
    const user = findUserByUsername(username);
    const book = findBookByTitle(bookTitle);

    if (!user) return 'USER_NOT_FOUND';
    if (!book) return 'BOOK_NOT_FOUND';
    if (!user.borrowedBooks.includes(bookTitle)) {
        return 'USER_DOESNT_HAVE_BOOK';
    }

    user.returnBook(bookTitle);
    book.currentBorrower = null;
    book.dueDate = null;

    if (book.hasHolds()) {
        book.status = 'On Hold';
    } else {
        book.status = 'Available';
    }

    return 'SUCCESS';
}

function placeHold(username, bookTitle) {
    const user = findUserByUsername(username);
    const book = findBookByTitle(bookTitle);

    if (!user) return 'USER_NOT_FOUND';
    if (!book) return 'BOOK_NOT_FOUND';
    if (book.hasHold(username)) return 'ALREADY_HAS_HOLD';

    book.addHold(username);
    return 'SUCCESS';
}

function checkNotifications(username) {
    const notifications = [];
    
    for (const book of catalogue) {
        if (
//        book.status === 'On Hold' &&
            book.currentBorrower === null && 
            book.getNextHolder() === username) {
            notifications.push({
                bookTitle: book.title,
                author: book.author,
                message: `"${book.title}" by ${book.author} is now available for you to borrow!`
            });
        }
    }
    
    return notifications;
}

// ===== API Endpoints =====

// Reset endpoint for testing
app.post('/api/reset', (req, res) => {
    initializeLibrary();
    currentUser = null;
    res.json({ message: 'Library reset to initial state' });
});

// Authentication
app.post('/api/login', (req, res) => {
    const { username, password } = req.body;
    const user = findUserByCredentials(username, password);
    
    if (user) {
        currentUser = username;
        res.json({ success: true, username: user.username });
    } else {
        res.status(401).json({ error: 'Invalid credentials' });
    }
});

app.post('/api/logout', (req, res) => {
    currentUser = null;
    res.json({ success: true });
});

app.get('/api/current-user', (req, res) => {
    if (currentUser) {
        const user = findUserByUsername(currentUser);
        res.json({ 
            username: currentUser,
            borrowedBooksCount: user.getBorrowedBooksCount()
        });
    } else {
        res.status(401).json({ error: 'No user logged in' });
    }
});

// Catalogue
app.get('/api/catalogue', (req, res) => {
    const catalogueData = catalogue.map(book => {
        let displayStatus = book.status;
        
        // Show as Available to next holder
        if (book.status === 'On Hold' && currentUser && book.getNextHolder() === currentUser) {
            displayStatus = 'Available';
        }
        
        return {
            title: book.title,
            author: book.author,
            status: displayStatus,
            dueDate: book.dueDate,
            holdQueueSize: book.holdQueue.length,
            isNextInQueue: book.getNextHolder() === currentUser
        };
    });
    
    res.json(catalogueData);
});

// Borrowed books
app.get('/api/borrowed-books', (req, res) => {
    if (!currentUser) {
        return res.status(401).json({ error: 'Not logged in' });
    }
    
    const user = findUserByUsername(currentUser);
    const borrowedBooks = user.borrowedBooks.map(title => {
        const book = findBookByTitle(title);
        return {
            title: book.title,
            author: book.author,
            dueDate: book.dueDate
        };
    });
    
    res.json(borrowedBooks);
});

// Borrow book
app.post('/api/borrow', (req, res) => {
    if (!currentUser) {
        return res.status(401).json({ error: 'Not logged in' });
    }
    
    const { bookTitle } = req.body;
    const result = borrowBook(currentUser, bookTitle);
    
    if (result === 'SUCCESS') {
        const book = findBookByTitle(bookTitle);
        res.json({ 
            success: true, 
            message: 'Book borrowed successfully',
            dueDate: book.dueDate
        });
    } else {
        res.status(400).json({ error: result });
    }
});

// Return book
app.post('/api/return', (req, res) => {
    if (!currentUser) {
        return res.status(401).json({ error: 'Not logged in' });
    }
    
    const { bookTitle } = req.body;
    const result = returnBook(currentUser, bookTitle);
    
    if (result === 'SUCCESS') {
        res.json({ success: true, message: 'Book returned successfully' });
    } else {
        res.status(400).json({ error: result });
    }
});

// Place hold
app.post('/api/hold', (req, res) => {
    if (!currentUser) {
        return res.status(401).json({ error: 'Not logged in' });
    }
    
    const { bookTitle } = req.body;
    const result = placeHold(currentUser, bookTitle);
    
    if (result === 'SUCCESS') {
        const book = findBookByTitle(bookTitle);
        res.json({ 
            success: true, 
            message: 'Hold placed successfully',
            queuePosition: book.holdQueue.length
        });
    } else {
        res.status(400).json({ error: result });
    }
});

// Notifications
app.get('/api/notifications', (req, res) => {
    if (!currentUser) {
        return res.status(401).json({ error: 'Not logged in' });
    }
    
    const notifications = checkNotifications(currentUser);
    res.json(notifications);
});

// Redirect root to login
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'login.html'));
});

app.get('/login.html', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'login.html'));
});

app.get('/library.html', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'library.html'));
});

// Start server
app.listen(PORT, () => {
    console.log(`Library Management System running at http://localhost:${PORT}/`);
});