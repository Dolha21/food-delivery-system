package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

// Command Imports
import org.example.command.Command;
import org.example.command.CreateProductNetworkCommand;
import org.example.command.FetchMenuNetworkCommand;
import org.example.command.UpdateProductNetworkCommand;
import org.example.command.DeleteProductNetworkCommand;

// Template Export Imports
import org.example.export.CsvExport;
import org.example.export.DataExportTemplate;
import org.example.export.JsonExport;
import org.example.model.entity.Product;
import org.example.model.entity.User;

import java.io.IOException;

public class MenuController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> sortComboBox;
    @FXML private ComboBox<String> exportFormatBox;
    @FXML private ListView<Product> productList;
    @FXML private HBox adminControls;
    @FXML private TextField nameField;
    @FXML private TextField priceField;

    // JavaFX automatically injects the active language bundle here!
    @FXML private java.util.ResourceBundle resources;

    private User viewedRestaurant; // The menu we are looking at

    @FXML
    public void initialize() {
        exportFormatBox.getItems().addAll("CSV", "JSON");
        exportFormatBox.getSelectionModel().selectFirst();
        sortComboBox.getItems().addAll("Price: Low to High", "Price: High to Low", "Name: A-Z");
    }

    // --- CHAT FEATURE ---
    @FXML
    private void handleOpenChat() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/chat.fxml"));

            // Pass the magically injected bundle to the Chat screen!
            if (resources != null) {
                loader.setResources(resources);
            }

            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));

            ChatController chatCtrl = loader.getController();
            String username = (org.example.utilities.Session.currentUser != null)
                    ? org.example.utilities.Session.currentUser.getUsername()
                    : "Guest";

            // Initialize the chat with the username and the active translations
            chatCtrl.initializeChat(username, resources);

            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- SECURITY CONTEXT ---
    public void setRestaurantContext(User loggedInUser, User selectedRestaurant) throws IOException, InterruptedException {
        this.viewedRestaurant = selectedRestaurant;

        adminControls.setVisible(false);
        adminControls.setManaged(false);

        if (loggedInUser != null) {
            boolean isAdmin = "ADMIN".equals(loggedInUser.getRole());
            boolean isOwner = "RESTAURANT".equals(loggedInUser.getRole()) && loggedInUser.getId() == selectedRestaurant.getId();

            if (isAdmin || isOwner) {
                adminControls.setVisible(true);
                adminControls.setManaged(true);
            }
        }

        refreshMenu();
    }

    private void refreshMenu() throws IOException, InterruptedException {
        if (viewedRestaurant == null) return;

        ObservableList<Product> currentData = productList.getItems();
        if (currentData == null) {
            currentData = FXCollections.observableArrayList();
            productList.setItems(currentData);
        }

        Command fetchCmd = new FetchMenuNetworkCommand(viewedRestaurant.getId(), currentData);
        fetchCmd.execute();
    }

    @FXML
    private void handleAdd() {
        if (viewedRestaurant == null) return;

        try {
            String name = nameField.getText();
            double price = Double.parseDouble(priceField.getText());

            Product newProduct = new Product(0, name, price, viewedRestaurant.getId());

            Command createCmd = new CreateProductNetworkCommand(newProduct);
            createCmd.execute();

            clearInputs();
            refreshMenu();
        } catch (NumberFormatException | IOException | InterruptedException e) {
            showAlert("Error", "Please enter a valid numeric price.");
        }
    }

    @FXML
    private void handleUpdate() {
        Product selectedItem = productList.getSelectionModel().getSelectedItem();
        if (selectedItem == null) return;

        try {
            String newName = nameField.getText();
            double newPrice = Double.parseDouble(priceField.getText());

            Product updatedProduct = new Product(selectedItem.getId(), newName, newPrice, viewedRestaurant.getId());

            Command updateCmd = new UpdateProductNetworkCommand(updatedProduct);
            updateCmd.execute();

            clearInputs();
            refreshMenu();
        } catch (NumberFormatException | IOException | InterruptedException e) {
            showAlert("Error", "Please enter a valid numeric price.");
        }
    }

    @FXML
    private void handleDelete() throws IOException, InterruptedException {
        Product selectedItem = productList.getSelectionModel().getSelectedItem();
        if (selectedItem == null) return;

        Command deleteCmd = new DeleteProductNetworkCommand(selectedItem.getId());
        deleteCmd.execute();

        refreshMenu();
    }

    @FXML
    private void handleExport() throws Exception {
        String selectedFormat = exportFormatBox.getValue();
        ObservableList<Product> currentData = productList.getItems();

        if (currentData == null || currentData.isEmpty()) return;

        DataExportTemplate exportTemplate = null;
        String fileName = "";

        if ("CSV".equals(selectedFormat)) {
            exportTemplate = new CsvExport();
            fileName = "menu_export.csv";
        } else if ("JSON".equals(selectedFormat)) {
            exportTemplate = new JsonExport();
            fileName = "menu_export.json";
        }

        if (exportTemplate != null) {
            exportTemplate.exportResource(currentData, fileName);
            showAlert("Success", "Exported successfully to " + fileName);
        }
    }

    private void clearInputs() {
        nameField.clear();
        priceField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}