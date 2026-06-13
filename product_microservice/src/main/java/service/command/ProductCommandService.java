package service.command;

import model.Product;
import java.sql.*;

public class ProductCommandService {
    private final String URL = "jdbc:postgresql://localhost:5432/product_db";
    private final String USER = "postgres";
    private final String PASS = "admin";

    // COMMAND: Create (Insert)
    public void createProduct(Product product) {
        if (product.getPrice() < 0) throw new IllegalArgumentException("Price cannot be negative.");
        String sql = "INSERT INTO products (name, price, restaurant_id) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, product.getName());
            stmt.setDouble(2, product.getPrice());
            stmt.setInt(3, product.getRestaurantId());
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // COMMAND: Update (Modify existing)
    public void updateProduct(Product product) {
        if (product.getPrice() < 0) throw new IllegalArgumentException("Price cannot be negative.");
        String sql = "UPDATE products SET name = ?, price = ?, restaurant_id = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, product.getName());
            stmt.setDouble(2, product.getPrice());
            stmt.setInt(3, product.getRestaurantId());
            stmt.setInt(4, product.getId()); // The ID tells SQL exactly which row to change
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // COMMAND: Delete (Remove existing)
    public void deleteProduct(int id) {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id); // The ID tells SQL exactly which row to delete
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}