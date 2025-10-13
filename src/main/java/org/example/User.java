package org.example;

public class User {
    private String username;
    private String password;
    private int borrowedBooksCount;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.borrowedBooksCount = 0;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public int getBorrowedBooksCount() {
        return borrowedBooksCount;
    }
}
