package Db;

import entities.User;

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

    public synchronized void insert(User user) {
        userDb.incert(user);
    }

    public void deleteAll() {
        userDb.deleteAll();
    }
}
