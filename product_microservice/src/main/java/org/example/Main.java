package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import service.command.ProductCommandService;
import service.query.ProductQueryService;
import model.Product;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws Exception {

        // --- 1. START THE WEBSOCKET CHAT SERVER ---
        try {
            ChatServer chatServer = new ChatServer(new InetSocketAddress(8083));
            chatServer.start();
            System.out.println("WebSocket Chat Server running on port 8083...");
        } catch (Exception e) {
            System.err.println("Warning: Chat Server failed to start.");
        }

        // --- 2. INITIALIZE SERVICES ---
        ProductCommandService commandService = new ProductCommandService();
        ProductQueryService queryService = new ProductQueryService();

        // --- 3. START THE HTTP REST SERVER ---
        HttpServer server = HttpServer.create(new InetSocketAddress(8082), 0);

        // 1. CREATE Endpoint (POST)
        server.createContext("/api/products/create", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                try {
                    String body = new String(exchange.getRequestBody().readAllBytes());
                    Product p = parseJsonToProduct(body);
                    commandService.createProduct(p);
                    sendResponse(exchange, 201, "Product created via CQRS!");
                } catch (Exception e) {
                    sendError(exchange, 400, "Failed to create product: " + e.getMessage());
                }
            }
        });

        // 2. UPDATE Endpoint (PUT)
        server.createContext("/api/products/update", exchange -> {
            if ("PUT".equals(exchange.getRequestMethod())) {
                try {
                    String body = new String(exchange.getRequestBody().readAllBytes());
                    Product p = parseJsonToProduct(body);
                    commandService.updateProduct(p);
                    sendResponse(exchange, 200, "Product updated via CQRS!");
                } catch (Exception e) {
                    sendError(exchange, 400, "Failed to update product: " + e.getMessage());
                }
            }
        });

        // 3. DELETE Endpoint (DELETE)
        server.createContext("/api/products/delete/", exchange -> {
            if ("DELETE".equals(exchange.getRequestMethod())) {
                try {
                    String path = exchange.getRequestURI().getPath();
                    int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
                    commandService.deleteProduct(id);
                    sendResponse(exchange, 200, "Product deleted via CQRS!");
                } catch (Exception e) {
                    sendError(exchange, 400, "Invalid product ID provided for deletion.");
                }
            }
        });

        // 4. READ Endpoint (GET)
        server.createContext("/api/products", exchange -> {
            if ("GET".equals(exchange.getRequestMethod())) {
                try {
                    String query = exchange.getRequestURI().getQuery();
                    int restId = Integer.parseInt(query.split("=")[1]);

                    String jsonResponse = queryService.getProductsJsonByRestaurant(restId);

                    // Add standard content type for JSON responses
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    sendResponse(exchange, 200, jsonResponse);
                } catch (Exception e) {
                    sendError(exchange, 400, "Bad Request: Missing or invalid restaurantId");
                }
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Product Microservice running on port 8082...");
    }

    // --- Helper Methods to make the server work ---

    private static void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    // Updated parser: Now throws an exception on bad data so sendError() can catch it gracefully!
    private static Product parseJsonToProduct(String json) {
        try {
            int id = 0;
            if (json.contains("\"id\"")) {
                id = Integer.parseInt(json.split("\"id\":")[1].split(",")[0].trim());
            }
            String name = json.split("\"name\":")[1].split("\"")[1];
            double price = Double.parseDouble(json.split("\"price\":")[1].split(",")[0].trim());
            int restId = Integer.parseInt(json.split("\"restaurantId\":")[1].split("}")[0].trim());

            return new Product(id, name, price, restId);
        } catch (Exception e) {
            System.err.println("Failed to parse JSON from UI: " + json);
            throw new IllegalArgumentException("Invalid JSON payload format.");
        }
    }

    // Graceful Error formatting
    private static void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        String timestamp = java.time.LocalDateTime.now().toString();
        // Create the structured JSON error object
        String errorJson = String.format("{\"message\": \"%s\", \"code\": %d, \"timestamp\": \"%s\"}", message, statusCode, timestamp);

        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, errorJson.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(errorJson.getBytes());
        os.close();
    }
}