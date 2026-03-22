package com.example.simpletodo.controller;

import com.example.simpletodo.model.SqliteTaskDAO;
import com.example.simpletodo.model.Task;
import com.example.simpletodo.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class MainController {

    @FXML
    private Label usernameLabel;

    @FXML
    private TextField taskInput;

    @FXML
    private ListView<String> taskListView;

    private User currentUser;
    private final SqliteTaskDAO taskDAO = new SqliteTaskDAO();

    public void setUser(User user) {
        this.currentUser = user;
        usernameLabel.setText("Welcome, " + user.getUserName());
        loadTasks();
    }

    @FXML
    protected void onAddTaskClick() {
        String description = taskInput.getText();

        if (description.trim().isEmpty()) {
            return;
        }

        Task task = new Task(currentUser.getUserId(), description);
        task.setCompleted(false);
        taskDAO.addTask(task);

        taskInput.clear();
        loadTasks();
    }

    @FXML
    protected void onDeleteTaskClick() {
        int selectedIndex = taskListView.getSelectionModel().getSelectedIndex();

        if (selectedIndex == -1) {
            return;
        }

        List<Task> tasks = taskDAO.getTasksByUser(currentUser.getUserId());
        Task task = tasks.get(selectedIndex);
        taskDAO.deleteTask(task.getTaskId());
        loadTasks();
    }

    @FXML
    protected void onLogoutClick(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/simpletodo/login-view.fxml")
            );
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("Login");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadTasks() {
        taskListView.getItems().clear();

        List<Task> tasks = taskDAO.getTasksByUser(currentUser.getUserId());

        for (Task task : tasks) {
            String taskText = task.getDescription();
            if (task.isCompleted()) {
                taskText += " (Completed)";
            }
            taskListView.getItems().add(taskText);
        }
    }
}