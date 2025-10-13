package org.example;

public class Book {
    String title;
    String author;
    String status;
    String dueDate;

    Book(String title, String author){
        this.title = title;
        this.author = author;
        this.status = "Available";
        this.dueDate = null;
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

}
