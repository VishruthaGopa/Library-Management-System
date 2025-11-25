// library.js
const API_BASE = '/api';

// Check if user is logged in
async function checkAuth() {
    try {
        const response = await fetch(`${API_BASE}/current-user`);
        if (!response.ok) {
            window.location.href = '/';
            return false;
        }
        const user = await response.json();
        document.getElementById('currentUsername').textContent = user.username;
        return true;
    } catch (error) {
        console.error('Auth check error:', error);
        window.location.href = '/';
        return false;
    }
}

// Initialize page
async function init() {
    const isAuthenticated = await checkAuth();
    if (isAuthenticated) {
        await loadNotifications();
        await loadBorrowedBooks();
        await loadCatalogue();
        await updateBorrowedCount();
    }
}

// Helper functions for messages
function showError(message) {
    const messageArea = document.getElementById('messageArea');
    messageArea.innerHTML = `<div class="error" data-testid="error-message">${message}</div>`;
    setTimeout(() => messageArea.innerHTML = '', 5000);
}

function showSuccess(message) {
    const messageArea = document.getElementById('messageArea');
    messageArea.innerHTML = `<div class="success" data-testid="success-message">${message}</div>`;
    setTimeout(() => messageArea.innerHTML = '', 5000);
}

// Load notifications
async function loadNotifications() {
    try {
        const response = await fetch(`${API_BASE}/notifications`);
        const notifications = await response.json();
        
        const notificationsArea = document.getElementById('notificationsArea');
        if (notifications.length > 0) {
            notificationsArea.innerHTML = '<h3>🔔 Hold Notifications</h3>' +
                notifications.map(n => 
                    `<div class="notification" data-testid="notification">${n.message}<br><small>You can borrow it from the Library Catalogue below.</small></div>`
                ).join('');
        } else {
            notificationsArea.innerHTML = '';
        }
    } catch (error) {
        console.error('Error loading notifications:', error);
    }
}

// Update borrowed count
async function updateBorrowedCount() {
    try {
        const response = await fetch(`${API_BASE}/current-user`);
        const user = await response.json();
        document.getElementById('borrowedCount').textContent = 
            `${user.borrowedBooksCount}/3`;
    } catch (error) {
        console.error('Error updating count:', error);
    }
}

// Load catalogue
async function loadCatalogue() {
    try {
        const response = await fetch(`${API_BASE}/catalogue`);
        const books = await response.json();
        
        const tbody = document.getElementById('catalogueBody');
        tbody.innerHTML = books.map(book => {
            const statusClass = book.status === 'Available' ? 'book-status-available' :
                              book.status === 'On Hold' ? 'book-status-onhold' :
                              'book-status-unavailable';
            
            let actionButton = `<button onclick="attemptBorrow('${escapeHtml(book.title)}')" data-testid="borrow-${book.title}">Borrow</button>`;
            
            return `
                <tr data-testid="book-row" id="book-row-${escapeHtml(book.title).replace(/\s+/g, '-')}">
                    <td data-testid="book-title"><strong>${escapeHtml(book.title)}</strong></td>
                    <td>${escapeHtml(book.author)}</td>
                    <td class="${statusClass}" data-testid="book-status">${book.status}${book.dueDate ? ` (Due: ${book.dueDate})` : ''}</td>
                    <td class="action-cell">${actionButton}</td>
                </tr>
            `;
        }).join('');
    } catch (error) {
        console.error('Error loading catalogue:', error);
        showError('Failed to load catalogue');
    }
}

// Load borrowed books
async function loadBorrowedBooks() {
    try {
        const response = await fetch(`${API_BASE}/borrowed-books`);
        const books = await response.json();
        
        const noBooksMsg = document.getElementById('noBooksMessage');
        const table = document.getElementById('borrowedTable');
        
        if (books.length === 0) {
            noBooksMsg.classList.remove('hidden');
            table.classList.add('hidden');
        } else {
            noBooksMsg.classList.add('hidden');
            table.classList.remove('hidden');
            
            const tbody = document.getElementById('borrowedBody');
            tbody.innerHTML = books.map(book => `
                <tr data-testid="borrowed-book-row">
                    <td data-testid="borrowed-book-title"><strong>${escapeHtml(book.title)}</strong></td>
                    <td>${escapeHtml(book.author)}</td>
                    <td data-testid="book-due-date">${book.dueDate}</td>
                    <td><button onclick="returnBook('${escapeHtml(book.title)}')" data-testid="return-${book.title}">Return</button></td>
                </tr>
            `).join('');
        }
    } catch (error) {
        console.error('Error loading borrowed books:', error);
        showError('Failed to load borrowed books');
    }
}

// Helper function to escape HTML
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// Attempt to borrow - follows Java checkBookAvailability logic
async function attemptBorrow(bookTitle) {
    try {
        const response = await fetch(`${API_BASE}/borrow`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ bookTitle })
        });

        const result = await response.json();

        if (response.ok) {
            // SUCCESS
            showSuccess(`Book borrowed successfully! Due date: ${result.dueDate}`);
            await loadCatalogue();
            await loadBorrowedBooks();
            await updateBorrowedCount();
            await loadNotifications();
        } else {
            // Handle error cases from Java logic
            const errorCode = result.error;
            
            if (errorCode === 'AT_BORROWING_LIMIT') {
                showError('You have reached the 3-book borrowing limit.');
                offerHold(bookTitle);
            } else if (errorCode === 'BOOK_UNAVAILABLE') {
                showError('This book is currently unavailable.');
                offerHold(bookTitle);
            } else if (errorCode === 'ALREADY_HAS_BOOK') {
                showError('You already have this book checked out.');
            } else if (errorCode === 'ALREADY_HAS_HOLD') {
                showError('You already have a hold on this book.');
            } else {
                showError(result.error || 'Failed to borrow book');
            }
        }
    } catch (error) {
        console.error('Borrow error:', error);
        showError('Error borrowing book');
    }
}

// Offer hold option in the table
function offerHold(bookTitle) {
    const rowId = 'book-row-' + bookTitle.replace(/\s+/g, '-');
    const row = document.getElementById(rowId);
    
    if (!row) return;
    
    const actionCell = row.querySelector('.action-cell');
    
    actionCell.innerHTML = `
        <div style="display: flex; flex-direction: column; gap: 8px;">
            <button disabled style="opacity: 0.6;" data-testid="borrow-disabled-${escapeHtml(bookTitle)}">Borrow</button>
            <div style="font-weight: 600; color: #4a5568; font-size: 12px;" data-testid="hold-prompt-${escapeHtml(bookTitle)}">Would you like to place a hold?</div>
            <div style="display: flex; gap: 5px;">
                <button onclick="placeHold('${bookTitle.replace(/'/g, "\\'")}', true)" data-testid="hold-yes-${escapeHtml(bookTitle)}" style="padding: 7px 14px; font-size: 12px;">✓ Yes</button>
                <button onclick="cancelHold('${bookTitle.replace(/'/g, "\\'")}', '${rowId}')" data-testid="hold-no-${escapeHtml(bookTitle)}" style="padding: 7px 14px; font-size: 12px; background: #718096;">✗ No</button>
            </div>
        </div>
    `;
}

// Cancel hold offer and restore borrow button
function cancelHold(bookTitle, rowId) {
    const row = document.getElementById(rowId);
    if (row) {
        const actionCell = row.querySelector('.action-cell');
        actionCell.innerHTML = `<button onclick="attemptBorrow('${escapeHtml(book.title)}')" data-testid="borrow-${book.title}">Borrow</button>`;
    }
}

// Cancel hold offer and restore borrow button
function cancelHold(bookTitle, rowId) {
    const row = document.getElementById(rowId);
    if (row) {
        const actionCell = row.querySelector('.action-cell');
        actionCell.innerHTML = `<button onclick="attemptBorrow('${bookTitle.replace(/'/g, "\\'")}')">Borrow</button>`;
    }
}

// Place hold
async function placeHold(bookTitle, fromOffer = false) {
    try {
        const response = await fetch(`${API_BASE}/hold`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ bookTitle })
        });

        const result = await response.json();

        if (response.ok) {
            showSuccess(`Hold placed successfully. You are position #${result.queuePosition} in line.`);
            
            // Update the action cell to show hold placed
            const rowId = 'book-row-' + bookTitle.replace(/\s+/g, '-');
            const row = document.getElementById(rowId);
            if (row && fromOffer) {
                const actionCell = row.querySelector('.action-cell');
                actionCell.innerHTML = `<span style="color: #718096;">Hold placed (#${result.queuePosition})</span>`;
            }
            
            await loadCatalogue();
        } else {
            if (result.error === 'ALREADY_HAS_HOLD') {
                showError('You already have a hold on this book.');
            } else {
                showError(result.error || 'Failed to place hold');
            }
        }
    } catch (error) {
        console.error('Hold error:', error);
        showError('Error placing hold');
    }
}

// Return book
async function returnBook(bookTitle) {
    try {
        const response = await fetch(`${API_BASE}/return`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ bookTitle })
        });

        if (response.ok) {
            showSuccess('Book returned successfully');
            await loadBorrowedBooks();
            await loadCatalogue();
            await updateBorrowedCount();
            await loadNotifications();
        } else {
            const error = await response.json();
            showError(error.error || 'Failed to return book');
        }
    } catch (error) {
        console.error('Return error:', error);
        showError('Error returning book');
    }
}


// Logout
document.getElementById('logoutButton').addEventListener('click', async () => {
    try {
        await fetch(`${API_BASE}/logout`, { method: 'POST' });
        window.location.href = '/';
    } catch (error) {
        console.error('Logout error:', error);
    }
});

// Initialize when page loads
init();