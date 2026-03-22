package com.example.simpletodo.controller;

import com.example.simpletodo.model.SqliteTaskDAO;
import com.example.simpletodo.model.Task;
import com.example.simpletodo.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.Parent;


import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML
    private Label usernameLabel;

    @FXML
    private TextField taskInput;

    @FXML
    private ListView<Task> taskListView;

    @FXML
    private Label avatarLabel;

    private User currentUser;
    private final SqliteTaskDAO taskDAO = new SqliteTaskDAO();

    @FXML
    public void initialize() {
        taskListView.setCellFactory(list -> new TaskCell());
    }

    public void setUser(User user) {
        this.currentUser = user;
        usernameLabel.setText(user.getUserName());
        avatarLabel.setText(String.valueOf(user.getUserName().charAt(0)).toUpperCase());
        loadTasks();
    }

    @FXML
    protected void onAddTaskClick() {
        if (currentUser == null) return;

        String description = taskInput.getText().trim();
        if (description.isEmpty()) return;

        Task task = new Task(currentUser.getUserId(), description);
        task.setCompleted(false);
        taskDAO.addTask(task);
        taskInput.clear();
        loadTasks();
    }

    private void onEditTask(Task task) {
        TextInputDialog dialog = new TextInputDialog(task.getDescription());
        dialog.setTitle("Edit Task");
        dialog.setHeaderText(null);
        dialog.setContentText("Update task:");

        dialog.getDialogPane().setStyle(
                "-fx-background-color: #F7F5F2; -fx-font-family: 'Verdana';"
        );
        dialog.getDialogPane().lookupButton(ButtonType.OK).setStyle(
                "-fx-background-color: #1A1A2E; -fx-text-fill: white;"
                        + "-fx-font-family: 'Verdana'; -fx-background-radius: 6;"
        );

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newDescription -> {
            String trimmed = newDescription.trim();
            if (!trimmed.isEmpty() && !trimmed.equals(task.getDescription())) {
                task.setDescription(trimmed);
                taskDAO.updateTask(task);
                loadTasks();
            }
        });
    }


    private void onDeleteTask(Task task) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Task");
        confirm.setHeaderText(null);
        confirm.setContentText("Delete \"" + task.getDescription() + "\"?");

        confirm.getDialogPane().setStyle(
                "-fx-background-color: #F7F5F2; -fx-font-family: 'Verdana';"
        );
        confirm.getDialogPane().lookupButton(ButtonType.OK).setStyle(
                "-fx-background-color: #E94560; -fx-text-fill: white;"
                        + "-fx-font-family: 'Verdana'; -fx-background-radius: 6;"
        );
        confirm.getDialogPane().lookupButton(ButtonType.CANCEL).setStyle(
                "-fx-background-color: #1A1A2E; -fx-text-fill: white;"
                        + "-fx-font-family: 'Verdana'; -fx-background-radius: 6;"
        );

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                taskDAO.deleteTask(task.getTaskId());
                loadTasks();
            }
        });
    }


    private void onToggleTask(Task task) {
        task.setCompleted(!task.isCompleted());
        taskDAO.updateTask(task);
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
        if (currentUser == null) return;
        List<Task> tasks = taskDAO.getTasksByUser(currentUser.getUserId());
        taskListView.getItems().addAll(tasks);
    }


    private class TaskCell extends ListCell<Task> {

        private final HBox row         = new HBox(12);
        private final CheckBox checkBox = new CheckBox();
        private final Label taskLabel   = new Label();
        private final Region spacer     = new Region();
        private final Button editBtn    = new Button("Edit");
        private final Button deleteBtn  = new Button("Delete");

        public TaskCell() {
            super();

            // ── Checkbox style ─────────────────────────────────────────────
            checkBox.setStyle("-fx-cursor: hand;");

            // ── Task label ─────────────────────────────────────────────────
            taskLabel.setStyle(
                    "-fx-font-family: 'Verdana'; -fx-font-size: 13px; -fx-text-fill: #1A1A2E;"
            );
            taskLabel.setWrapText(true);
            taskLabel.setMaxWidth(320);

            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

            editBtn.setStyle(
                    "-fx-font-family: 'Verdana'; -fx-font-size: 11px;"
                            + "-fx-background-color: #1A1A2E; -fx-text-fill: #FFFFFF;"
                            + "-fx-background-radius: 6; -fx-padding: 5 12 5 12;"
                            + "-fx-cursor: hand;"
            );

            deleteBtn.setStyle(
                    "-fx-font-family: 'Verdana'; -fx-font-size: 11px;"
                            + "-fx-background-color: #E94560; -fx-text-fill: #FFFFFF;"
                            + "-fx-background-radius: 6; -fx-padding: 5 12 5 12;"
                            + "-fx-cursor: hand;"
            );

            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(10, 16, 10, 16));
            row.setStyle(
                    "-fx-background-color: #FFFFFF;"
                            + "-fx-background-radius: 10;"
                            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 8, 0, 0, 2);"
            );
            row.getChildren().addAll(checkBox, taskLabel, spacer, editBtn, deleteBtn);

            checkBox.setOnAction(e -> {
                Task task = getItem();
                if (task != null) onToggleTask(task);
            });

            editBtn.setOnAction(e -> {
                Task task = getItem();
                if (task != null) onEditTask(task);
            });

            deleteBtn.setOnAction(e -> {
                Task task = getItem();
                if (task != null) onDeleteTask(task);
            });
        }

        @Override
        protected void updateItem(Task task, boolean empty) {
            super.updateItem(task, empty);

            if (empty || task == null) {
                setGraphic(null);
                setStyle("-fx-background-color: transparent;");
                return;
            }

            checkBox.setSelected(task.isCompleted());

            if (task.isCompleted()) {
                taskLabel.setText(task.getDescription());
                taskLabel.setStyle(
                        "-fx-font-family: 'Verdana'; -fx-font-size: 13px;"
                                + "-fx-text-fill: #AAAAAA; -fx-strikethrough: true;"
                );
            } else {
                taskLabel.setText(task.getDescription());
                taskLabel.setStyle(
                        "-fx-font-family: 'Verdana'; -fx-font-size: 13px;"
                                + "-fx-text-fill: #1A1A2E;"
                );
            }

            VBox.setMargin(row, new Insets(0, 0, 8, 0));
            setPadding(new Insets(4, 0, 4, 0));
            setStyle("-fx-background-color: transparent;");
            setGraphic(row);
        }
    }
}