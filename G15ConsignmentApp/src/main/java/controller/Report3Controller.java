
package controller;

import model.Report3Model;
import model.Report3Model.ReportRow;
import view.Report3View;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class Report3Controller implements ActionListener {

    private final Report3View view;
    private final Report3Model model;

    public Report3Controller(
            Report3View view,
            Report3Model model) {

        this.view = view;
        this.model = model;

        view.addActionListeners(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        switch (e.getActionCommand()) {

            case "Generate" ->
                    generateReport();

            case "Clear" ->
                    view.clearFilters();

            case "Back" ->
                    view.dispose();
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

            List<ReportRow> rows = model.generateReport(
                    startDate,
                    endDate,
                    view.getStoreNo(),
                    view.getProductCode(),
                    view.getCategory(),
                    minimum
            );

            view.displayResults(rows);

            if (rows.isEmpty()) {
                view.showMessage(
                        "No qualifying sales matched the selected filters.");
            }

        } catch (DateTimeParseException ex) {

            view.showMessage(
                    "Enter valid dates using YYYY-MM-DD.");

        } catch (NumberFormatException ex) {

            view.showMessage(
                    "Minimum gross sales must be a valid peso amount.");

        } catch (IllegalArgumentException ex) {

            view.showMessage(ex.getMessage());

        } catch (Exception ex) {

            view.showMessage(
                    "Unable to generate Report 3: " + ex.getMessage());

            ex.printStackTrace();
        }
    }
}
