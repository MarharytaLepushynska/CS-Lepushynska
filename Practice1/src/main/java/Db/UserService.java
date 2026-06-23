package Db;

import entities.User;

import java.sql.Connection;
import java.util.Collection;

public class UserService {
    private UserDb userDb;

    public UserService() {
        userDb = new UserDb("jdbc:mysql://localhost:3306/store_db", "root", "root");
    }

    public synchronized User authenticate(String username, String password) {
        User user = userDb.findByUsername(username);
        if(user == null || !user.getPassword().equals(password)) {
            return null;
        }

        return user;
    }
}
