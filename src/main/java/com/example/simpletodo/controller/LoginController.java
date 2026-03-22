package com.example.simpletodo.controller;

import com.example.simpletodo.model.SqliteUserDAO;
import com.example.simpletodo.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import javafx.scene.Parent;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private final SqliteUserDAO userDAO = new SqliteUserDAO();

    @FXML
    protected void onLoginClick(ActionEvent event) {
        String email    = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Please enter email and password");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showError("Please enter a valid email address");
            return;
        }

        User user = userDAO.validateLogin(email, password);

        if (user == null) {
            showError("Invalid email or password");
            passwordField.clear();
        } else {
            navigateTo(event, "/com/example/simpletodo/main-view.fxml", "Simple To-Do App", loader -> {
                MainController mainController = loader.getController();
                mainController.setUser(user);
            });
        }
    }

    @FXML
    protected void onSignUpClick(ActionEvent event) {
        navigateTo(event, "/com/example/simpletodo/signup-view.fxml", "Sign Up", null);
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
            showError("Could not open page. Please try again.");
        }
    }

    @FunctionalInterface
    private interface SceneCallback {
        void call(FXMLLoader loader);
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }
}