package com.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserDAO {

    private static final Logger LOGGER = Logger.getLogger(UserDAO.class.getName());
    private static final String DB_URL = "jdbc:oracle:thin:@localhost:1521:xe";
    private static final String DB_USERNAME = "test";
    private static final String DB_PASSWORD = "test";

    private Connection connection;

    public UserDAO() {
        initializeConnection();
    }

    private void initializeConnection() {
        try {
            connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            LOGGER.info("Database connection established successfully");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize database connection", e);
            throw new RuntimeException("Database connection error", e);
        }
    }

    public void createUser(User user) {
        String sql = "INSERT INTO users (id, name, family, user_name, pass_word, email, registration_date) " +
                "VALUES (users_seq.NEXTVAL, ?, ?, ?, ?, ?, ?)";
        PreparedStatement stmt = null;
        try {
            stmt = connection.prepareStatement(sql);
            setUserParameters(stmt, user);
            stmt.executeUpdate();
            LOGGER.info("User created successfully: " + user.getUserName());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating user", e);
            throw new RuntimeException("Error creating user", e);
        } finally {
            closePreparedStatement(stmt);
        }
    }

    public User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            stmt = connection.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
            return null;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving user", e);
            throw new RuntimeException("Error retrieving user", e);
        } finally {
            closeResultSet(rs);
            closePreparedStatement(stmt);
        }
    }

    public List<User> getAllUsers() {
        String sql = "SELECT * FROM users";
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<User> users = new ArrayList<>();
        try {
            stmt = connection.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
            return users;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all users", e);
            throw new RuntimeException("Error retrieving all users", e);
        } finally {
            closeResultSet(rs);
            closePreparedStatement(stmt);
        }
    }

    public void updateUser(User user) {
        String sql = "UPDATE users SET name = ?, family = ?, user_name = ?, pass_word = ?, email = ?, " +
                "registration_date = ? WHERE id = ?";
        PreparedStatement stmt = null;
        try {
            stmt = connection.prepareStatement(sql);
            setUserParameters(stmt, user);
            stmt.setLong(7, user.getId());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                LOGGER.info("User updated successfully: " + user.getUserName());
            } else {
                LOGGER.warning("No user found with ID: " + user.getId());
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating user", e);
            throw new RuntimeException("Error updating user", e);
        } finally {
            closePreparedStatement(stmt);
        }
    }

    public void deleteUser(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        PreparedStatement stmt = null;
        try {
            stmt = connection.prepareStatement(sql);
            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                LOGGER.info("User deleted successfully with ID: " + id);
            } else {
                LOGGER.warning("No user found with ID: " + id);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting user", e);
            throw new RuntimeException("Error deleting user", e);
        } finally {
            closePreparedStatement(stmt);
        }
    }

    private void setUserParameters(PreparedStatement stmt, User user) throws SQLException {
        stmt.setString(1, user.getName());
        stmt.setString(2, user.getFamily());
        stmt.setString(3, user.getUserName());
        stmt.setString(4, user.getPassWord());
        stmt.setString(5, user.getEmail());
        stmt.setDate(6, new java.sql.Date(user.getRegistrationDate().getTime()));
    }

    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        return new User(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("family"),
                rs.getString("user_name"),
                rs.getString("pass_word"),
                rs.getString("email"),
                rs.getDate("registration_date")
        );
    }

    public void closePreparedStatement(PreparedStatement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing PreparedStatement", e);
            }
        }
    }

    public void closeResultSet(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing ResultSet", e);
            }
        }
    }

    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                LOGGER.info("Database connection closed successfully");
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing database connection", e);
            }
        }
    }
}