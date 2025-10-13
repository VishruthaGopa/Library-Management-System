package org.example;
import java.util.ArrayList;

public class UserManager {
    private ArrayList<User> users;

    public UserManager() {
        users = new ArrayList<>();
    }

    public void initializeUsers() {
    }

    public int getUserCount() {
        return 0;
    }

    public User getUser(int index) {
        return new User("", "");
    }
}
