package service.query;

import java.sql.*;

public class ProductQueryService {
    // Make sure these match your PostgreSQL credentials!
    private final String URL = "jdbc:postgresql://localhost:5432/product_db";
    private final String USER = "postgres";
    private final String PASS = "admin";

    // QUERY: Read data without modifying it
    public String getProductsJsonByRestaurant(int restaurantId) {
        StringBuilder json = new StringBuilder("[");
        String sql = "SELECT * FROM products WHERE restaurant_id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Inject the restaurant ID safely into the SQL query
            stmt.setInt(1, restaurantId);
            ResultSet rs = stmt.executeQuery();
            boolean first = true;

            // Loop through every row found in the database
            while (rs.next()) {
                if (!first) json.append(", ");

                // Manually construct the JSON string for each product
                json.append(String.format(
                        "{\"id\": %d, \"name\": \"%s\", \"price\": %s, \"restaurantId\": %d}",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("restaurant_id")
                ));
                first = false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // If the database fails, return an empty JSON array so the UI doesn't crash
            return "[]";
        }

        json.append("]");
        return json.toString();
    }
}