package com.example.simpletodo.model;

public class Task {
    private int userId;
    private int taskId;
    private String description;
    private boolean completed;

    public Task (int userId, String description) {
        if (description.length() > 50) {
            throw new IllegalArgumentException("Task Description cannot be longer than 50 characters.");
        }

        this.userId = userId;
        this.description = description;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId;}

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        if (description.length() > 50) {
            throw new IllegalArgumentException("Task Description cannot be longer than 50 characters.");
        }
        this.description = description;
    }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
