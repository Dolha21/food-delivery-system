package service.query;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;

public class ProductQueryServiceTest {

    private ProductQueryService queryService;
    private final String URL = "jdbc:postgresql://localhost:5432/product_db";
    private final String USER = "postgres";
    private final String PASS = "admin";

    @BeforeEach
    public void setUp() throws SQLException {
        queryService = new ProductQueryService();
        // Setup predictable test data under a dummy restaurant ID (888)
        insertDummyProduct(888, "Query Pizza", 12.00);
        insertDummyProduct(888, "Query Soda", 2.50);
    }

    @AfterEach
    public void tearDown() throws SQLException {
        // Clean up data isolation safety
        String sql = "DELETE FROM products WHERE restaurant_id = 888";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }

    @Test
    public void testGetProductsJsonByRestaurant() {
        // Execute query
        String jsonResult = queryService.getProductsJsonByRestaurant(888);

        // Verify JSON properties and constraints
        assertNotNull(jsonResult);
        assertTrue(jsonResult.startsWith("[") && jsonResult.endsWith("]"), "Result must be a JSON Array.");
        assertTrue(jsonResult.contains("\"name\": \"Query Pizza\""), "JSON should contain the first item data.");
        assertTrue(jsonResult.contains("\"price\": 12.0"), "JSON should retain accurate object pricing state.");
        assertTrue(jsonResult.contains("\"name\": \"Query Soda\""), "JSON should contain multiple objects if present.");
    }

    @Test
    public void testGetProductsJsonEmptyRestaurant() {
        // Execute query on an ID that doesn't exist
        String jsonResult = queryService.getProductsJsonByRestaurant(99999);

        // Verify it handles empty sets gracefully without crashes
        assertNotNull(jsonResult);
        assertEquals("[]", jsonResult.trim(), "Empty database records must return empty JSON array string brackets.");
    }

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
}