package org.example.command;

import javafx.application.Platform;
import org.example.model.entity.Product;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class UpdateProductNetworkCommand implements Command {
    private final Product product;

    public UpdateProductNetworkCommand(Product product) {
        this.product = product;
    }

    @Override
    public void execute() {
        try {
            HttpClient client = HttpClient.newHttpClient();

            // Manually formatting the JSON payload
            String jsonPayload = String.format(
                    "{\"id\": %d, \"name\": \"%s\", \"price\": %s, \"restaurantId\": %d}",
                    product.getId(), product.getName(), product.getPrice(), product.getRestaurantId()
            );

            // Sending a PUT request to update the resource
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8082/api/products/update"))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Update Status: " + response.statusCode());

            if (response.statusCode() == 200 || response.statusCode() == 201) {
            } else {
                // Graceful Error Handling
                String errorJson = response.body();
                Platform.runLater(() -> {
                    try {
                        // Extract the message from the structured JSON
                        String errorMessage = errorJson.split("\"message\":")[1].split("\"")[1];
                        showAlert("Server Error", errorMessage);
                    } catch (Exception e) {
                        showAlert("Error", "An unexpected network error occurred.");
                    }
                });
            } // <--- This brace closes the 'else' block

        } catch (Exception e) { // <--- This catches the main outer 'try' block
            e.printStackTrace();
            showAlert("Connection Error", "Could not connect to the server.");
        }
    }

    // Helper method to show alerts gracefully without crashing the JavaFX thread
    private void showAlert(String title, String message) {
        javafx.application.Platform.runLater(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}