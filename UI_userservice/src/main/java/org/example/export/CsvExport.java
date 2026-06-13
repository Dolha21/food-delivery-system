package org.example.export;

import org.example.model.entity.Product;
import java.util.List;

public class CsvExport extends DataExportTemplate {

    @Override
    protected String transformData(List<Product> products) {
        StringBuilder csv = new StringBuilder();

        // 1. Add the CSV header row
        csv.append("id,name,price,restaurant_id\n");

        // 2. Loop through and add the data rows
        for (Product p : products) {
            csv.append(p.getId()).append(",")
                    .append(p.getName()).append(",")
                    .append(p.getPrice()).append(",")
                    .append(p.getRestaurantId()).append("\n");
        }

        return csv.toString(); // Hand it back to the base class to save!
    }
}