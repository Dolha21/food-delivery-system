package org.example.export;

import org.example.model.entity.Product;
import java.util.List;

public class JsonExport extends DataExportTemplate {

    @Override
    protected String transformData(List<Product> products) {
        StringBuilder json = new StringBuilder("[\n");

        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            json.append("  {\n")
                    .append("    \"id\": ").append(p.getId()).append(",\n")
                    .append("    \"name\": \"").append(p.getName()).append("\",\n")
                    .append("    \"price\": ").append(p.getPrice()).append("\n")
                    .append("  }").append(i < products.size() - 1 ? "," : "").append("\n");
        }

        json.append("]");
        return json.toString(); // Hand the formatted text back to the base class!
    }
}