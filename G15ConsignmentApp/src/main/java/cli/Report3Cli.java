package cli;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.Report3Model;
import model.Report3Model.ReportRow;

public class Report3Cli {
    private final CliInput input;
    private final Report3Model model;

    public Report3Cli(CliInput input, Report3Model model) {
        this.input = input;
        this.model = model;
    }

    public void run() {
        System.out.println();
        System.out.println("Report 3: Recorded Gross Sales by Store and Product | Member 3");
        LocalDate startDate = input.requiredDate("Start date (YYYY-MM-DD): ");
        LocalDate endDate = input.requiredDate("End date (YYYY-MM-DD): ");
        if (startDate.isAfter(endDate)) {
            System.out.println("Start date cannot be after end date.");
            return;
        }

        String storeNo = input.optional("Store number filter (optional): ");
        String productCode = input.optional("Product code filter (optional): ");
        String category = input.optionalCategory();
        BigDecimal minimumGross = input.requiredNonNegativeMoney("Minimum group gross sales: ");

        try {
            List<ReportRow> rows = model.generateReport(startDate, endDate, storeNo, productCode, category, minimumGross);
            if (rows.isEmpty()) {
                System.out.println("No matching store-product groups found.");
                return;
            }
            System.out.println("Store | Product | Unit | Sale Count | Qty Sold | Gross Sales");
            for (ReportRow row : rows) {
                System.out.println(row.storeNo + " " + row.storeName
                        + " | " + row.productCode + " " + row.productName
                        + " | " + row.unit
                        + " | " + row.saleCount
                        + " | " + row.quantitySold
                        + " | PHP " + row.grossSales);
            }
        } catch (IllegalArgumentException | SQLException exception) {
            System.out.println("Error: " + exception.getMessage());
        }
    }
}
