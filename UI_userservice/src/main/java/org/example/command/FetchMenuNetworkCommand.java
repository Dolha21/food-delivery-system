package org.example.command;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import org.example.model.entity.Product;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class FetchMenuNetworkCommand implements Command {
    private final int restaurantId;
    private final ObservableList<Product> targetList;

    public FetchMenuNetworkCommand(int restaurantId, ObservableList<Product> targetList) {
        this.restaurantId = restaurantId;
        this.targetList = targetList;
    }

    @Override
    public void execute() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8082/api/products?restaurantId=" + restaurantId))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            // Inside your Command's execute() method after client.send(...)
            if (response.statusCode() == 200 || response.statusCode() == 201) {
                // Success logic...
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
            if (response.statusCode() == 200) {
                String json = response.body().trim();

                // This forces the UI update to happen on the correct JavaFX thread
                Platform.runLater(() -> {
                    targetList.clear(); // Empty the old list

                    // Unpack the text back into Java Objects
                    if (json.length() > 2) {
                        String cleanJson = json.substring(1, json.length() - 1); // remove [ ]
                        String[] items = cleanJson.split("},\\s*\\{"); // split objects

                        for (String item : items) {
                            try {
                                item = item.replace("{", "").replace("}", "");

                                int id = Integer.parseInt(item.split("\"id\":")[1].split(",")[0].trim());
                                String name = item.split("\"name\":")[1].split("\"")[1];
                                double price = Double.parseDouble(item.split("\"price\":")[1].split(",")[0].trim());
                                int restId = Integer.parseInt(item.split("\"restaurantId\":")[1].split(",|}")[0].trim());

                                // ACTUALLY add the item to the UI list!
                                targetList.add(new Product(id, name, price, restId));
                            } catch (Exception e) {
                                System.err.println("Failed to parse product: " + item);
                            }
                        }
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