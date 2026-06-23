package Db;

import entities.User;

import java.sql.*;

public class UserDb {
    private final Connection connection;

    public UserDb(String dbUrl, String dbUser, String dbPass) {
        try {
            this.connection = DriverManager.getConnection(dbUrl, dbUser, dbPass);
        } catch (SQLException e) {
            throw new RuntimeException("Can't connect to MySQL DB", e);
        }
    }

    public User findByUsername(String username) {
        try(PreparedStatement ps = connection.prepareStatement("select * from User where username = ?")) {
            ps.setString(1, username);

            try(ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getString("username"), rs.getString("password"));
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Can't get user by username: " + username, e);
        }
    }
}
