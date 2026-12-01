package controller;

import model.ProductPlacementCoverageModel;
import view.ProductPlacementCoverageView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.sql.SQLException;

public class ProductPlacementCoverageController
        implements ActionListener {

    private final ProductPlacementCoverageView view;
    private final ProductPlacementCoverageModel model;

    public ProductPlacementCoverageController(
            ProductPlacementCoverageView view,
            ProductPlacementCoverageModel model) {

        this.view = view;
        this.model = model;

        view.addActionListeners(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        String command = e.getActionCommand();

        switch (command) {

            case "GenerateReport":
                generateReport();
                break;

            case "ClearFilters":
                view.clearFilters();
                view.setReportInfo(
            "Owner: Darla de Guzman | Date Basis: Placement Date"
            );
            break;

            case "Back":
                view.closeWindow();
                break;
        }
    }

    private void generateReport() {

        try {

            LocalDate startDate =
                LocalDate.parse(view.getStartDate());

            LocalDate endDate =
                LocalDate.parse(view.getEndDate());

            if (startDate.isAfter(endDate)) {
                view.showMessage(
                    "Start date cannot be later than end date."
                );
                return;
            }

            String productCode = view.getProductCode();
            String category = view.getCategory();
            String storeNo = view.getStoreNo();

            int minimumLines = view.getMinimumLines();

            var results = model.getReport(
                startDate,
                endDate,
                productCode,
                category,
                storeNo,
                minimumLines
            );

            view.displayReport(results);

            // Prepare report information
            String productFilter = productCode.isEmpty()
                ? "All" : productCode;

            String categoryFilter = category.isEmpty()
                ? "All" : category;

            String storeFilter = storeNo.isEmpty()
                ? "All" : storeNo;

            // Display report information
            String reportInfo =
                "<html>"
                + "Owner: Darla de Guzman | Date Basis: Placement Date"
                + "<br>"
                + "Period: " + startDate + " to " + endDate
                + " (Inclusive)"
                + "<br>"
                + "Product: " + productFilter
                + " | Category: " + categoryFilter
                + " | Store: " + storeFilter
                + " | Minimum Placement Lines: " + minimumLines
                + "</html>";

view.setReportInfo(reportInfo);

        } catch (DateTimeParseException e) {

            view.showMessage(
                "Invalid date. Please use YYYY-MM-DD."
            );

        } catch (IllegalArgumentException e) {

            view.showMessage(e.getMessage());

        } catch (SQLException e) {

            view.showMessage(
                "Unable to generate report: " + e.getMessage()
            );
        }
    }
}
