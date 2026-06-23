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

    public void incert(User user) {
        try(PreparedStatement ps = connection.prepareStatement("INSERT INTO User(username, password) values (?, ?)")) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());

            int inserted = ps.executeUpdate();
            if (inserted < 1) {
                throw new RuntimeException("Insert failed");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int deleteAll() {
        try(PreparedStatement ps = connection.prepareStatement("delete from User")) {
            int deleted = ps.executeUpdate();
            return deleted;
        } catch (SQLException e) {
            throw new RuntimeException("Can't delete all users", e);
        }
    }
}
