package org.example;
import java.util.ArrayList;

public class UserManager {
    private ArrayList<User> users;

    public UserManager() {
        users = new ArrayList<User>();
    }

    public void initializeUsers() {
        users.add(new User("alice", "pass123"));
        users.add(new User("bob", "pass456"));
        users.add(new User("charlie", "pass789"));
    }

    public int getUserCount() {
        return users.size();
    }

    public User getUser(int index) {
        return users.get(index);
    }

    public User findUserByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

}
