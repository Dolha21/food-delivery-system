package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.model.entity.User;
import org.example.model.repository.UserRepository;
import org.example.model.service.UserService;
import org.example.utilities.DatabaseConnection;
import org.example.utilities.Session;


public class LoginController {
    @FXML private TextField userField;
    @FXML private PasswordField passField;
    private MainController mainController;

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML private void handleLogin() {
        try {
            UserService userService = new UserService(new UserRepository(DatabaseConnection.getInstance().getConnection()));
            User user = userService.authenticate(userField.getText(), passField.getText());

            if (user != null) {
                Session.currentUser = user;
                mainController.updateUIForRole();
                ((Stage) userField.getScene().getWindow()).close();
            } else {
                Alert a = new Alert(Alert.AlertType.ERROR, "Invalid credentials!");
                a.show();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML private void handleGuest() {
        Session.currentUser = null;
        mainController.updateUIForRole();
        ((Stage) userField.getScene().getWindow()).close();
    }
}