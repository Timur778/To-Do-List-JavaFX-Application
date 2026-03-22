package com.example.simpletodo.model;

import java.sql.*;

public class SqliteUserDAO implements IUserDAO {
    private final Connection connection;

    public SqliteUserDAO () {
        connection = SqliteConnection.getInstance();
        createTable();
    }

    private void createTable() {
        try {
            Statement statement = connection.createStatement();
            String query = "CREATE TABLE IF NOT EXISTS users ("
                    + "userId INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "userName VARCHAR NOT NULL,"
                    + "email VARCHAR NOT NULL UNIQUE,"
                    + "password VARCHAR NOT NULL"
                    + ")";
            statement.execute(query);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void createUser(User user) {
        try {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO users (userName, email, password) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );

            statement.setString(1, user.getUserName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());

            statement.executeUpdate();

            ResultSet generatedKeys = statement.getGeneratedKeys();
            if (generatedKeys.next()) {
                user.setUserId(generatedKeys.getInt(1));
            }

        } catch (SQLException e) {
            System.err.println("Error finding user by email: " + e.getMessage());
        }
    }
    @Override
    public User findUserByEmail(String email) {
        // 1. Match the column names defined in your createTable() method
        String sql = "SELECT userId, userName, email, password FROM users WHERE email = ?";

        // 2. Use the 'connection' field already initialized in your constructor
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User(
                            rs.getString("userName"),
                            rs.getString("email"),
                            rs.getString("password")
                    );
                    user.setUserId(rs.getInt("userId"));
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding user by email: " + e.getMessage());
        }

        return null;
    }

    @Override
    public User validateLogin(String email, String password) {
        User user = findUserByEmail(email);

        if (user != null && user.getPassword().equals(password)) {
            return user;
        }

        return null;
    }
}
