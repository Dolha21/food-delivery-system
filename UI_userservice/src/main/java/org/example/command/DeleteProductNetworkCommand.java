package org.example.command;

import javafx.application.Platform;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class DeleteProductNetworkCommand implements Command {
    private final int productId;

    public DeleteProductNetworkCommand(int productId) {
        this.productId = productId;
    }

    @Override
    public void execute() {
        try {
            HttpClient client = HttpClient.newHttpClient();

            // Sending a DELETE request. We attach the ID to the URL.
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8082/api/products/delete/" + productId))
                    .DELETE()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Delete Status: " + response.statusCode());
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

        } catch (Exception e) {
            e.printStackTrace();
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