package com.example.simpletodo.model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqliteTaskDAO implements ITaskDAO {
    private final Connection connection;

    public SqliteTaskDAO() {
        connection = SqliteConnection.getInstance();
        createTable();
    }

    private void createTable() {
        try (Statement statement = connection.createStatement()) {
            statement.execute(
                    "CREATE TABLE IF NOT EXISTS tasks ("
                            + "taskId INTEGER PRIMARY KEY AUTOINCREMENT,"
                            + "userId INTEGER NOT NULL,"
                            + "description VARCHAR NOT NULL,"
                            + "completed INTEGER NOT NULL DEFAULT 0,"
                            + "FOREIGN KEY (userId) REFERENCES users(userId)"
                            + ")"
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void addTask(Task task) {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO tasks (userId, description, completed) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
        )) {
            statement.setInt(1, task.getUserId());
            statement.setString(2, task.getDescription());
            statement.setBoolean(3, task.isCompleted());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    task.setTaskId(generatedKeys.getInt(1));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void updateTask(Task task) {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE tasks SET description = ?, completed = ? WHERE taskId = ?"
        )) {
            statement.setString(1, task.getDescription());
            statement.setBoolean(2, task.isCompleted());
            statement.setInt(3, task.getTaskId());
            statement.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteTask(int taskId) {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM tasks WHERE taskId = ?"
        )) {
            statement.setInt(1, taskId);
            statement.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Task> getTasksByUser(int userId) {
        List<Task> tasks = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(
                // ── 6. Order by completed so active tasks appear first ──────
                "SELECT * FROM tasks WHERE userId = ? ORDER BY completed ASC, taskId ASC"
        )) {
            statement.setInt(1, userId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Task task = new Task(userId, rs.getString("description"));
                    task.setTaskId(rs.getInt("taskId"));
                    task.setCompleted(rs.getBoolean("completed"));
                    tasks.add(task);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return tasks;
    }
}