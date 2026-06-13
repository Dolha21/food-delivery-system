package export;
import model.Product;
import java.util.List;

public class CsvExport extends DataExportTemplate {
    @Override
    protected String transform(List<Product> data) {
        StringBuilder csv = new StringBuilder("ID,Name,Price\n");
        for (Product p : data) {
            csv.append(p.getId()).append(",").append(p.getName()).append(",").append(p.getPrice()).append("\n");
        }
        return csv.toString();
    }
}