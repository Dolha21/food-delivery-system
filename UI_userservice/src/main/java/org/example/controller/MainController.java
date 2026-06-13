package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import org.example.model.entity.User;
import org.example.model.repository.UserRepository;
import org.example.model.service.UserService;
import org.example.utilities.DatabaseConnection;
import org.example.utilities.Session;

import java.util.Locale;
import java.util.ResourceBundle;

public class MainController {
    @FXML private ListView<User> restaurantList;
    @FXML private Button loginButton, deleteResButton;
    @FXML private Label statusLabel;
    @FXML private ComboBox<String> languageBox;

    // 1. Declare the currentBundle and default it to English
    private ResourceBundle currentBundle = ResourceBundle.getBundle("bundles.messages", new Locale("en"));
    private UserService userService;

    public void initialize() {
        try {
            userService = new UserService(new UserRepository(DatabaseConnection.getInstance().getConnection()));
            refreshList();

            languageBox.getItems().addAll("English", "Română");
            languageBox.setValue("English");

            languageBox.setOnAction(e -> switchLanguage(languageBox.getValue()));

            // Initialize translations on startup
            switchLanguage("English");

            restaurantList.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && restaurantList.getSelectionModel().getSelectedItem() != null) {
                    openMenu(restaurantList.getSelectionModel().getSelectedItem());
                }
            });
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void refreshList() throws Exception {
        restaurantList.getItems().setAll(userService.getRestaurants());
    }

    // 2. We now use currentBundle to translate the dynamic labels!
    public void updateUIForRole() {
        if (Session.currentUser != null) {
            statusLabel.setText(currentBundle.getString("main.status.logged") + " " + Session.currentUser.getUsername() + " (" + Session.currentUser.getRole() + ")");
            loginButton.setText(currentBundle.getString("main.btn.logout"));
            deleteResButton.setVisible("ADMIN".equals(Session.currentUser.getRole()));
        } else {
            statusLabel.setText(currentBundle.getString("main.status.visitor"));
            loginButton.setText(currentBundle.getString("main.btn.login"));
            deleteResButton.setVisible(false);
        }
    }

    // 3. Updates the bundle globally and refreshes the text
    private void switchLanguage(String lang) {
        Locale locale = lang.equals("Română") ? new Locale("ro") : new Locale("en");
        currentBundle = ResourceBundle.getBundle("bundles.messages", locale);

        deleteResButton.setText(currentBundle.getString("main.btn.delete"));
        updateUIForRole();
    }

    @FXML private void handleAuth() throws Exception {
        if (Session.currentUser != null) {
            Session.currentUser = null;
            updateUIForRole();
        } else {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));

            // Pass the translation bundle to the Login screen
            loader.setResources(currentBundle);

            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));

            LoginController loginCtrl = loader.getController();
            loginCtrl.setMainController(this);
            stage.show();
        }
    }

    @FXML private void handleDeleteUser() throws Exception {
        User selected = restaurantList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            userService.removeUser(selected.getId());
            refreshList();
        }
    }

    private void openMenu(User restaurant) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/menu.fxml"));

            // Pass the translation bundle to the Menu screen
            loader.setResources(currentBundle);

            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));

            // Translate the window title using the bundle
            stage.setTitle(restaurant.getUsername() + " - " + currentBundle.getString("menu.title"));

            MenuController menuCtrl = loader.getController();
            menuCtrl.setRestaurantContext(Session.currentUser, restaurant);

            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void handleOpenChat() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/chat.fxml"));

            // Pass the translation bundle to the Chat screen
            loader.setResources(currentBundle);

            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Live Chat");

            ChatController chatCtrl = loader.getController();

            String username = (Session.currentUser != null)
                    ? Session.currentUser.getUsername()
                    : "Guest";

            // Pass the username AND the bundle to initialize the Chat!
            chatCtrl.initializeChat(username, currentBundle);

            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}