package org.example;
import java.util.Queue;
import java.util.LinkedList;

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

    public User getNextHolder() {
        return holdQueue.peek();
    }

    public int getHoldQueueSize() {
        return 0;
    }

    public void setCurrentBorrower(User user) {
        this.currentBorrower = user;
    }

}
