package org.example.export;

import org.example.model.entity.Product;
import java.util.List;

public class XmlExport extends DataExportTemplate {

    @Override
    protected String transformData(List<Product> products) {
        StringBuilder xml = new StringBuilder();

        // 1. Add the standard XML header and root tag
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<products>\n");

        // 2. Loop through and build the XML tree
        for (Product p : products) {
            xml.append("  <product>\n")
                    .append("    <id>").append(p.getId()).append("</id>\n")
                    .append("    <name>").append(p.getName()).append("</name>\n")
                    .append("    <price>").append(p.getPrice()).append("</price>\n")
                    .append("    <restaurantId>").append(p.getRestaurantId()).append("</restaurantId>\n")
                    .append("  </product>\n");
        }

        // 3. Close the root tag
        xml.append("</products>");

        return xml.toString(); // Hand it back to the base class to save!
    }
}