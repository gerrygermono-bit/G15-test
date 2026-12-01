
package controller;

import model.Report4Model;
import model.Report4Model.ReportRow;
import view.Report4View;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class Report4Controller implements ActionListener {

    private final Report4View view;
    private final Report4Model model;

    public Report4Controller(
            Report4View view,
            Report4Model model) {

        this.view = view;
        this.model = model;

        view.addActionListeners(this);
    }

    @Override
    public void actionPerformed(ActionEvent event) {

        switch (event.getActionCommand()) {

            case "Generate" -> generateReport();

            case "Clear" -> view.clearFilters();

            case "Back" -> view.dispose();

            default -> {
            }
        }
    }

    private void generateReport() {

        try {
            LocalDate startDate =
                    LocalDate.parse(view.getStartDate());

            LocalDate endDate =
                    LocalDate.parse(view.getEndDate());

            BigDecimal minimum =
                    new BigDecimal(view.getMinimum());

            if (minimum.signum() < 0) {
                view.showMessage(
                        "Minimum amount cannot be negative."
                );
                return;
            }

            List<ReportRow> results = model.generateReport(
                    startDate,
                    endDate,
                    view.getStoreNo(),
                    view.getCityName(),
                    view.getPaymentMethod(),
                    minimum
            );

            view.displayResults(results);

            if (results.isEmpty()) {
                view.showMessage(
                        "No qualifying receipts matched the selected filters."
                );
            }

        } catch (DateTimeParseException exception) {

            view.showMessage(
                    "Enter valid dates using YYYY-MM-DD."
            );

        } catch (NumberFormatException exception) {

            view.showMessage(
                    "Minimum amount must be a valid peso amount."
            );

        } catch (IllegalArgumentException exception) {

            view.showMessage(exception.getMessage());

        } catch (Exception exception) {

            view.showMessage(
                    "Unable to generate Report 4: "
                            + exception.getMessage()
            );

            exception.printStackTrace();
        }
    }
}
