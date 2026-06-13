package service.command;

import model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.*;

public class ProductCommandServiceTest {

    private ProductCommandService commandService;
    private final String URL = "jdbc:postgresql://localhost:5432/product_db";
    private final String USER = "postgres";
    private final String PASS = "admin";

    @BeforeEach
    public void setUp() {
        commandService = new ProductCommandService();
    }

    @Test
    public void testCreateProduct() throws SQLException {
        Product testProduct = new Product(0, "Test JUnit Burger", 9.99, 999);

        // Execute command
        assertDoesNotThrow(() -> commandService.createProduct(testProduct));

        // Verify database state directly via JDBC to prove it wrote successfully
        String sql = "SELECT * FROM products WHERE name = ? AND restaurant_id = 999";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "Test JUnit Burger");
            ResultSet rs = stmt.executeQuery();

            assertTrue(rs.next(), "Product should be inserted into the database.");
            assertEquals(9.99, rs.getDouble("price"), 0.01);
        }

        // Clean up test data
        cleanUpTestData();
    }

    @Test
    public void testUpdateProduct() throws SQLException {
        // Setup initial dummy product
        insertDummyProduct(999, "Before Update", 5.00);
        int generatedId = getDummyProductId("Before Update");

        Product updatedProduct = new Product(generatedId, "After Update", 7.50, 999);

        // Execute command
        assertDoesNotThrow(() -> commandService.updateProduct(updatedProduct));

        // Verify database state updates match changes
        String sql = "SELECT * FROM products WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, generatedId);
            ResultSet rs = stmt.executeQuery();

            assertTrue(rs.next());
            assertEquals("After Update", rs.getString("name"));
            assertEquals(7.50, rs.getDouble("price"), 0.01);
        }

        cleanUpTestData();
    }

    @Test
    public void testDeleteProduct() throws SQLException {
        // Setup initial product to delete
        insertDummyProduct(999, "Delete Me", 1.00);
        int generatedId = getDummyProductId("Delete Me");

        // Execute command
        assertDoesNotThrow(() -> commandService.deleteProduct(generatedId));

        // Verify database state is empty for that entry
        String sql = "SELECT * FROM products WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, generatedId);
            ResultSet rs = stmt.executeQuery();

            assertFalse(rs.next(), "Product should be removed from database.");
        }
    }

    @Test
    public void testNegativePriceThrowsException() {
        Product invalidProduct = new Product(0, "Free Error Food", -5.00, 1);
        assertThrows(IllegalArgumentException.class, () -> commandService.createProduct(invalidProduct));
    }

    // --- Helper Database Utilities for Isolation ---
    private void insertDummyProduct(int restId, String name, double price) throws SQLException {
        String sql = "INSERT INTO products (name, price, restaurant_id) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setDouble(2, price);
            stmt.setInt(3, restId);
            stmt.executeUpdate();
        }
    }

    private int getDummyProductId(String name) throws SQLException {
        String sql = "SELECT id FROM products WHERE name = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("id");
        }
        return -1;
    }

    private void cleanUpTestData() throws SQLException {
        String sql = "DELETE FROM products WHERE restaurant_id = 999";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }
}