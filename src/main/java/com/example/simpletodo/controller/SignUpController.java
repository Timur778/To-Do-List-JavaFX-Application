package com.example.simpletodo.controller;

import com.example.simpletodo.model.SqliteUserDAO;
import com.example.simpletodo.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.Parent;

import java.io.IOException;

public class SignUpController {

    @FXML
    private TextField usernameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label messageLabel;

    private final SqliteUserDAO userDAO = new SqliteUserDAO();

    @FXML
    protected void onCreateAccountClick(ActionEvent event) {
        String username         = usernameField.getText().trim();
        String email            = emailField.getText().trim();
        String password         = passwordField.getText().trim();
        String confirmPassword  = confirmPasswordField.getText().trim();

        if (username.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {
            showMessage("Please fill in all fields.", true);
            return;
        }

        if (username.length() < 2) {
            showMessage("Username must be at least 2 characters.", true);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showMessage("Please enter a valid email address.", true);
            return;
        }

        if (password.length() < 6) {
            showMessage("Password must be at least 6 characters.", true);
            return;
        }

        if (!password.equals(confirmPassword)) {
            showMessage("Passwords do not match.", true);
            confirmPasswordField.clear();
            return;
        }

        if (userDAO.findUserByEmail(email) != null) {
            showMessage("An account with this email already exists.", true);
            return;
        }

        User user = new User(username, email, password);
        userDAO.createUser(user);

        navigateTo(event, "/com/example/simpletodo/main-view.fxml", "Simple To-Do App", loader -> {
            MainController mainController = loader.getController();
            mainController.setUser(user);
        });
    }

    @FXML
    protected void onBackToLoginClick(ActionEvent event) {
        navigateTo(event, "/com/example/simpletodo/login-view.fxml", "Login", null);
    }

    private void navigateTo(ActionEvent event, String fxmlPath, String title, SceneCallback callback) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle(title);

            if (callback != null) {
                callback.call(loader);
            }

        } catch (IOException e) {
            e.printStackTrace();
            showMessage("Could not open page. Please try again.", true);
        }
    }

    @FunctionalInterface
    private interface SceneCallback {
        void call(FXMLLoader loader);
    }


    private void showMessage(String message, boolean isError) {
        messageLabel.setText(message);
        messageLabel.setStyle(
                "-fx-font-family: 'Verdana'; -fx-font-size: 11px; -fx-text-fill: "
                        + (isError ? "#E94560" : "#2ECC71") + ";"
        );
    }
}