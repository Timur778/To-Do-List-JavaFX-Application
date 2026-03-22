package com.example.simpletodo.model;

import java.util.List;

public interface ITaskDAO {
    void addTask(Task task);
    void updateTask (Task task);
    void deleteTask (int taskId);
    List<Task> getTasksByUser(int userId);
}