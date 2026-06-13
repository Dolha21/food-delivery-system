package export;
import model.Product;
import java.io.FileWriter;
import java.util.List;

public abstract class DataExportTemplate {

    // The Template Method: Defines the rigid steps
    public final void exportResource(List<Product> data, String filePath) {
        if (data == null || data.isEmpty()) return;
        String formattedData = transform(data); // Step 1
        writeOutput(formattedData, filePath);   // Step 2
    }

    // Subclasses MUST implement how to transform the data
    protected abstract String transform(List<Product> data);

    // Standardized file writing for all formats
    private void writeOutput(String data, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(data);
        } catch (Exception e) { e.printStackTrace(); }
    }
}