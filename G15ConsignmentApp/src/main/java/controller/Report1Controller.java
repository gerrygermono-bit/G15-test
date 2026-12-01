
package controller;

import model.Report1Model;
import model.Report1Model.ReportRow;
import view.Report1View;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class Report1Controller implements ActionListener {

    private final Report1View view;
    private final Report1Model model;

    public Report1Controller(
            Report1View view,
            Report1Model model) {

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

            int minimumLines =
                    Integer.parseInt(view.getMinimumLines());

            List<ReportRow> rows = model.generateReport(
                    startDate,
                    endDate,
                    view.getStoreNo(),
                    view.getCityName(),
                    view.getStoreStatus(),
                    minimumLines
            );

            view.displayResults(rows);

            if (rows.isEmpty()) {
                view.showMessage(
                        "No registered stores matched the selected filters.");
            }

        } catch (DateTimeParseException ex) {

            view.showMessage(
                    "Enter valid dates using YYYY-MM-DD.");

        } catch (NumberFormatException ex) {

            view.showMessage(
                    "Minimum placement lines must be a whole number.");

        } catch (IllegalArgumentException ex) {

            view.showMessage(ex.getMessage());

        } catch (Exception ex) {

            view.showMessage(
                    "Unable to generate Report 1: " + ex.getMessage());

            ex.printStackTrace();
        }
    }
}
