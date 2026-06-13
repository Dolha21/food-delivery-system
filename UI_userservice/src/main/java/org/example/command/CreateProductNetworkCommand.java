package org.example.command;

import javafx.application.Platform;
import org.example.model.entity.Product;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class CreateProductNetworkCommand implements Command {
    private final Product product;

    public CreateProductNetworkCommand(Product product) {
        this.product = product;
    }

    @Override
    public void execute() {
        try {
            // 1. Create a modern Java HTTP Client
            HttpClient client = HttpClient.newHttpClient();

            // 2. Build the JSON string manually (or use Gson/Jackson in a real app)
            String jsonPayload = String.format(
                    "{\"name\": \"%s\", \"price\": %s, \"restaurantId\": %d}",
                    product.getName(), product.getPrice(), product.getRestaurantId()
            );

            // 3. Build the POST request targeting your Product Microservice
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8082/api/products/create"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            // 4. Send it and wait for the response!
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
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
            }
            if (response.statusCode() == 201) {
                System.out.println("Success! Microservice replied: " + response.body());
            } else {
                System.err.println("Failed. Microservice returned code: " + response.statusCode());
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Could not connect to the Product Microservice. Is it running?");
        }
    }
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