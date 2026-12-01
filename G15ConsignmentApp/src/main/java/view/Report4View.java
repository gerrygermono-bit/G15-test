
package view;

import model.Report4Model.ReportRow;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.List;

public class Report4View extends JFrame {

    private final JTextField startDateField =
            new JTextField("2026-01-01");

    private final JTextField endDateField =
            new JTextField("2026-12-31");

    private final JTextField storeField =
            new JTextField();

    private final JTextField cityField =
            new JTextField();

    private final JTextField minimumField =
            new JTextField("0.00");

    private final JComboBox<String> paymentMethodBox =
            new JComboBox<>(new String[]{
                    "All", "Cash", "BankTransfer", "Check"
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
                            "Payment Method",
                            "Allocation Rows",
                            "Distinct Receipts",
                            "Distinct Sales",
                            "Total Allocated (PHP)"
                    }, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(tableModel);

    public Report4View() {

        setTitle("Report 4 - Recorded Supplier Receipts by Store and Method");
        setSize(1250, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(
                "RECORDED SUPPLIER RECEIPTS BY STORE AND METHOD",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBorder(
                BorderFactory.createEmptyBorder(14, 8, 8, 8)
        );

        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(
                BorderFactory.createEmptyBorder(8, 14, 14, 14)
        );

        JPanel filters = new JPanel(new GridLayout(0, 4, 8, 8));
        filters.setBorder(
                BorderFactory.createTitledBorder("Report Filters")
        );

        filters.add(new JLabel("Start Receipt Date (YYYY-MM-DD):"));
        filters.add(startDateField);

        filters.add(new JLabel("End Receipt Date (YYYY-MM-DD):"));
        filters.add(endDateField);

        filters.add(new JLabel("Store No. (optional):"));
        filters.add(storeField);

        filters.add(new JLabel("Current City (optional):"));
        filters.add(cityField);

        filters.add(new JLabel("Payment Method:"));
        filters.add(paymentMethodBox);

        filters.add(new JLabel("Minimum Group Amount (PHP):"));
        filters.add(minimumField);

        filters.add(generateButton);
        filters.add(clearButton);
        filters.add(backButton);

        content.add(filters, BorderLayout.NORTH);

        table.setRowHeight(25);
        table.setAutoCreateRowSorter(true);

        content.add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel note = new JLabel(
                "<html>Member 4 | Date basis: receipt date, inclusive. " +
                        "Allocation rows are not the same as receipt counts. " +
                        "A receipt with multiple allocations counts once. " +
                        "A sale may appear in multiple payment-method groups. " +
                        "This report shows allocated money received, not supplier dues.</html>"
        );

        note.setBorder(
                BorderFactory.createEmptyBorder(6, 4, 2, 4)
        );

        content.add(note, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
    }

    public void addActionListeners(ActionListener listener) {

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

    public String getPaymentMethod() {
        return (String) paymentMethodBox.getSelectedItem();
    }

    public String getMinimum() {
        return minimumField.getText().trim();
    }

    public void displayResults(List<ReportRow> rows) {

        tableModel.setRowCount(0);

        for (ReportRow row : rows) {
            tableModel.addRow(new Object[]{
                    row.storeNo,
                    row.storeName,
                    row.cityName,
                    row.paymentMethod,
                    row.allocationCount,
                    row.receiptCount,
                    row.distinctSales,
                    row.totalAllocated == null
                            ? BigDecimal.ZERO
                            : row.totalAllocated
            });
        }
    }

    public void clearFilters() {

        startDateField.setText("2026-01-01");
        endDateField.setText("2026-12-31");
        storeField.setText("");
        cityField.setText("");
        paymentMethodBox.setSelectedItem("All");
        minimumField.setText("0.00");

        tableModel.setRowCount(0);
    }

    public void showMessage(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Report 4",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
