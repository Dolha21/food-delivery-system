package org.example.export;

import org.example.model.entity.Product;

import java.io.FileWriter;
import java.util.List;

public abstract class DataExportTemplate {

    // THE TEMPLATE METHOD: It defines the strict step-by-step algorithm.
    // We make it 'final' so subclasses cannot mess up the order of operations.
    public final void exportResource(List<Product> products, String fileName) {
        // Step 1: Transform the data (Subclasses will do this)
        String formattedData = transformData(products);

        // Step 2: Write the output to the file (This base class handles it for everyone!)
        writeOutput(formattedData, fileName);
    }

    // Abstract step: Subclasses MUST define how to format the text
    protected abstract String transformData(List<Product> products);

    // Concrete step: The file writing logic is written once and shared by all formats
    private void writeOutput(String data, String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(data);
        } catch (Exception e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }
}