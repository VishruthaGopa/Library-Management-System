package org.example;
import java.util.Queue;
import java.util.LinkedList;
import java.util.List;
import java.util.ArrayList;

import java.time.LocalDate;

public class Book {
    String title;
    String author;
    String status;
    String dueDate;
    private User currentBorrower;
    private Queue<User> holdQueue;


    Book(String title, String author){
        this.title = title;
        this.author = author;
        this.status = "Available";
        this.dueDate = null;
        this.holdQueue = new LinkedList<>();
    }

    public String getTitle(){
        return title;
    }

    public String getAuthor(){
        return author;
    }

    public String getStatus() {
        return status;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getDisplayStatus() {
        if ("Checked Out".equals(status) && dueDate != null) {
            return status + " (Due: " + dueDate + ")";
        }
        return status;
    }

    public void addHold(User user) {
        if (!holdQueue.contains(user)) {
            holdQueue.offer(user);
        }
    }

    public void removeHold(User user) {
        holdQueue.remove(user);
    }

    public User getNextHolder() {
        return holdQueue.peek();
    }

    public boolean hasHold(User user) {
        return holdQueue.contains(user);
    }


    public int getHoldQueueSize() {
        return holdQueue.size();
    }

    public void setCurrentBorrower(User user) {
        this.currentBorrower = user;
    }

    public User getCurrentBorrower() {
        return currentBorrower;
    }

    public String calculateDueDate(LocalDate borrowDate) {
        return borrowDate.plusDays(14).toString();  // convert to YYYY-MM-DD format
    }

    public void borrowBook(User user) {
        this.currentBorrower = user;
        this.dueDate = calculateDueDate(LocalDate.now());
        this.status = "Checked Out";
    }

    public boolean hasHolds() {
        return !holdQueue.isEmpty();
    }

    public String getHoldQueueOrderUsernames() {
        List<String> userNames = new ArrayList<>();
        for (User user : holdQueue) {
            userNames.add(user.getUsername());
        }
        return String.join(", ", userNames);
    }


}
