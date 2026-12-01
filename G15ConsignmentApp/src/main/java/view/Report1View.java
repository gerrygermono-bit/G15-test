
package view;

import model.Report1Model.ReportRow;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class Report1View extends JFrame {

    private final JTextField startDateField =
            new JTextField("2024-11-01");

    private final JTextField endDateField =
            new JTextField("2026-10-31");

    private final JTextField storeField =
            new JTextField();

    private final JTextField cityField =
            new JTextField();

    private final JTextField minimumLinesField =
            new JTextField("0");

    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{
                    "All",
                    "Active",
                    "OnHold",
                    "Closed"
            });

    private final JButton generateButton =
            new JButton("Generate Report");

    private final JButton clearButton =
            new JButton("Clear Filters");

    private final JButton backButton =
            new JButton("Back");

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "Store No.",
                            "Store Name",
                            "Current City",
                            "Current State",
                            "Placement Lines",
                            "Delivery Documents",
                            "Distinct Products"
                    },
                    0
            ) {
                @Override
                public boolean isCellEditable(
                        int row, int column) {
                    return false;
                }
            };

    private final JTable table =
            new JTable(tableModel);

    public Report1View() {

        setTitle(
                "Report 1 - Store Placement Participation");

        setSize(1150, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(
                "STORE PLACEMENT PARTICIPATION",
                SwingConstants.CENTER
        );

        title.setFont(
                new Font("Arial", Font.BOLD, 20));

        title.setBorder(
                BorderFactory.createEmptyBorder(
                        14, 8, 8, 8));

        add(title, BorderLayout.NORTH);

        JPanel content =
                new JPanel(new BorderLayout(10, 10));

        content.setBorder(
                BorderFactory.createEmptyBorder(
                        8, 14, 14, 14));

        JPanel filters =
                new JPanel(new GridLayout(0, 4, 8, 8));

        filters.setBorder(
                BorderFactory.createTitledBorder(
                        "Report Filters"));

        filters.add(
                new JLabel("Start Placement Date (YYYY-MM-DD):"));
        filters.add(startDateField);

        filters.add(
                new JLabel("End Placement Date (YYYY-MM-DD):"));
        filters.add(endDateField);

        filters.add(
                new JLabel("Store No. (optional):"));
        filters.add(storeField);

        filters.add(
                new JLabel("Current City (optional):"));
        filters.add(cityField);

        filters.add(
                new JLabel("Current Store State:"));
        filters.add(statusBox);

        filters.add(
                new JLabel("Minimum Placement Lines:"));
        filters.add(minimumLinesField);

        filters.add(generateButton);
        filters.add(clearButton);
        filters.add(backButton);

        content.add(filters, BorderLayout.NORTH);

        table.setRowHeight(25);
        table.setAutoCreateRowSorter(true);

        content.add(
                new JScrollPane(table),
                BorderLayout.CENTER);

        JLabel note = new JLabel(
                "<html>Member 1 | Date basis: delivery/placement date, inclusive. " +
                "Stores registered on or before the selected end date are eligible. " +
                "A minimum of zero retains stores with no qualifying placement activity. " +
                "Delivery documents are counted distinctly even when they contain multiple product lines. " +
                "Current store state does not establish the state on earlier delivery dates. " +
                "These counts are not sales, receipts, or current stock balances.</html>"
        );

        note.setBorder(
                BorderFactory.createEmptyBorder(
                        6, 4, 2, 4));

        content.add(note, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
    }

    public void addActionListeners(
            ActionListener listener) {

        generateButton.setActionCommand("Generate");
        clearButton.setActionCommand("Clear");
        backButton.setActionCommand("Back");

        generateButton.addActionListener(listener);
        clearButton.addActionListener(listener);
        backButton.addActionListener(listener);
    }

    public String getStartDate() {
        return startDateField.getText().trim();
    }

    public String getEndDate() {
        return endDateField.getText().trim();
    }

    public String getStoreNo() {
        return storeField.getText().trim();
    }

    public String getCityName() {
        return cityField.getText().trim();
    }

    public String getStoreStatus() {
        return (String) statusBox.getSelectedItem();
    }

    public String getMinimumLines() {
        return minimumLinesField.getText().trim();
    }

    public void displayResults(
            List<ReportRow> rows) {

        tableModel.setRowCount(0);

        for (ReportRow row : rows) {

            tableModel.addRow(new Object[]{
                    row.storeNo,
                    row.storeName,
                    row.cityName,
                    row.storeStatus,
                    row.placementLineCount,
                    row.deliveryCount,
                    row.productCount
            });
        }
    }

    public void clearFilters() {

        startDateField.setText("2024-11-01");
        endDateField.setText("2026-10-31");

        storeField.setText("");
        cityField.setText("");

        statusBox.setSelectedItem("All");

        minimumLinesField.setText("0");

        tableModel.setRowCount(0);
    }

    public void showMessage(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Report 1",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
