package org.example;
import java.util.ArrayList;

public class UserManager {
    private ArrayList<User> users;

    public UserManager() {
        users = new ArrayList<User>();
    }

    public void initializeUsers() {
        users.add(new User("user", "pwd"));
        users.add(new User("vish", "vish123"));
        users.add(new User("bob", "bob123"));
    }

    public int getUserCount() {
        return users.size();
    }

    public User getUser(int index) {
        return users.get(index);
    }
}
