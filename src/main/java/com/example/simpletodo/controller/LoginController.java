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

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    protected void onLoginClick(ActionEvent event) {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter email and password");
            return;
        }

        SqliteUserDAO userDAO = new SqliteUserDAO();
        User user = userDAO.validateLogin(email, password);

        if (user == null) {
            errorLabel.setText("Invalid email or password");
        } else {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/simpletodo/main-view.fxml"));
                Parent root = loader.load();

                MainController mainController = loader.getController();
                mainController.setUser(user);

                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.getScene().setRoot(root);
                stage.setTitle("Simple To-Do App");

            } catch (IOException e) {
                e.printStackTrace();
                errorLabel.setText("Could not open main page");
            }
        }
    }

    @FXML
    protected void onSignUpClick(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/simpletodo/signup-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("Sign Up");

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Could not open sign up page");
        }
    }
}