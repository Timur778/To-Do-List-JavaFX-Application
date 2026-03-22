package com.example.simpletodo.controller;

import com.example.simpletodo.model.SqliteUserDAO;
import com.example.simpletodo.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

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

    @FXML
    protected void onCreateAccountClick(ActionEvent event) {
        String username = usernameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (username.trim().isEmpty() || email.trim().isEmpty()
                || password.trim().isEmpty() || confirmPassword.trim().isEmpty()) {
            messageLabel.setText("Please fill in all fields.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            messageLabel.setText("Passwords do not match.");
            return;
        }

        SqliteUserDAO userDAO = new SqliteUserDAO();

        User existingUser = userDAO.findUserByEmail(email);
        if (existingUser != null) {
            messageLabel.setText("An account with this email already exists.");
            return;
        }

        User user = new User(username, email, password);
        userDAO.createUser(user);

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/simpletodo/main-view.fxml")
            );
            Parent root = loader.load();

            MainController mainController = loader.getController();
            mainController.setUser(user);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("Simple To-Do App");

        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Could not open main page.");
        }
    }

    @FXML
    protected void onBackToLoginClick(ActionEvent event) {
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
            messageLabel.setText("Could not open login page.");
        }
    }
}