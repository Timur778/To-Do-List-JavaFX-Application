module com.example.simpletodo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.simpletodo to javafx.fxml;
    opens com.example.simpletodo.controller to javafx.fxml;

    exports com.example.simpletodo;
    exports com.example.simpletodo.controller;
    exports com.example.simpletodo.model;
}