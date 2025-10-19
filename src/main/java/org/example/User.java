package org.example;
import java.util.ArrayList;

public class User {
    private String username;
    private String password;
    private ArrayList<Book> borrowedBooks;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.borrowedBooks = new ArrayList<>();
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public int getBorrowedBooksCount() {
        return borrowedBooks.size();
    }

    public void borrowBook(Book book) {
        borrowedBooks.add(book);
    }

    public ArrayList<Book> getBorrowedBooks(){
        return new ArrayList<>(borrowedBooks);
    }

    public boolean returnBook(Book book) {
        return borrowedBooks.remove(book);
    }

}
