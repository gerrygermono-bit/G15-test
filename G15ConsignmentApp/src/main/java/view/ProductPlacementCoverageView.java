
package view;

import model.ProductPlacementCoverageModel.PlacementCoverage;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class ProductPlacementCoverageView extends JFrame {

    private JTextField startDateField = new JTextField("2024-11-01");
    private JTextField endDateField = new JTextField("2026-10-31");
    private JTextField productCodeField = new JTextField();
    private JTextField storeNoField = new JTextField();

    private JComboBox<String> categoryBox =
            new JComboBox<>(new String[]{
                "All", "Stationery", "Homeware",
                "Accessories", "Giftware"
            });

    private JSpinner minimumLinesSpinner =
            new JSpinner(new SpinnerNumberModel(0, 0, 999999, 1));

    private JButton generateButton = new JButton("Generate Report");
    private JButton clearButton = new JButton("Clear Filters");
    private JButton backButton = new JButton("Back");

    private DefaultTableModel tableModel;
    private JTable reportTable;

    private JLabel reportInfoLabel = new JLabel(
        "Owner: Darla de Guzman | Date Basis: Placement Date"
    );

    public ProductPlacementCoverageView() {

        setTitle("Product Placement Coverage");
        setSize(1250, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );
        root.setBackground(new Color(241, 246, 249));

        // TITLE PANEL
        JLabel title = new JLabel("PRODUCT PLACEMENT COVERAGE");
        title.setFont(new Font("Arial", Font.BOLD, 23));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(backButton, BorderLayout.EAST);

        // FILTER PANEL
        JPanel filters = new JPanel(new GridLayout(2, 4, 10, 10));
        filters.setBorder(
            BorderFactory.createTitledBorder("Report Filters")
        );
        filters.setBackground(Color.WHITE);

        addField(filters, "Start Date (YYYY-MM-DD):", startDateField);
        addField(filters, "End Date (YYYY-MM-DD):", endDateField);
        addField(filters, "Product Code (Optional):", productCodeField);
        addField(filters, "Category:", categoryBox);
        addField(filters, "Receiving Store No. (Optional):", storeNoField);
        addField(filters, "Minimum Placement Lines:", minimumLinesSpinner);

        filters.add(generateButton);
        filters.add(clearButton);

        // REPORT INFORMATION
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setOpaque(false);

        reportInfoLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        infoPanel.add(reportInfoLabel, BorderLayout.WEST);

        // COMBINE TITLE, REPORT INFORMATION AND FILTERS
        JPanel northPanel = new JPanel(new BorderLayout(8, 8));
        northPanel.setOpaque(false);

        northPanel.add(top, BorderLayout.NORTH);
        northPanel.add(infoPanel, BorderLayout.CENTER);
        northPanel.add(filters, BorderLayout.SOUTH);

        root.add(northPanel, BorderLayout.NORTH);

        // REPORT TABLE
        String[] columns = {
            "Product Code",
            "Product Name",
            "Category",
            "Unit",
            "Current State",
            "Placement Lines",
            "No. of Receiving Stores",
            "Total Quantity Placed"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportTable = new JTable(tableModel);
        reportTable.setRowHeight(28);
        reportTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // Set readable column widths
        int[] columnWidths = {
            100, // Product Code
            220, // Product Name
            120, // Category
            75,  // Unit
            120, // Current State
            130, // Placement Lines
            160, // Receiving Stores
            180  // Total Quantity Placed
        };

        for (int i = 0; i < columnWidths.length; i++) {
            reportTable.getColumnModel()
            .getColumn(i)
            .setPreferredWidth(columnWidths[i]);
        }

        // Add report table to scroll pane
        JScrollPane scroll = new JScrollPane(reportTable);

        scroll.setBorder(
            BorderFactory.createTitledBorder("Report Results")
        );

        // Add table to main window
        root.add(scroll, BorderLayout.CENTER);

        // Display the window contents
        setContentPane(root);
    }

    private void addField(
            JPanel panel, String label, Component field) {

        JPanel fieldPanel = new JPanel(new BorderLayout(3, 5));
        fieldPanel.setOpaque(false);

        fieldPanel.add(new JLabel(label), BorderLayout.NORTH);
        fieldPanel.add(field, BorderLayout.CENTER);

        panel.add(fieldPanel);
    }

    public void addActionListeners(ActionListener listener) {

        generateButton.setActionCommand("GenerateReport");
        clearButton.setActionCommand("ClearFilters");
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

    public String getProductCode() {
        return productCodeField.getText().trim();
    }

    public String getCategory() {
        String category = (String) categoryBox.getSelectedItem();
        return "All".equals(category) ? "" : category;
    }

    public String getStoreNo() {
        return storeNoField.getText().trim();
    }

    public int getMinimumLines() {
        return (Integer) minimumLinesSpinner.getValue();
    }

    public void setReportInfo(String details) {
        reportInfoLabel.setText(details);
    }

    public void displayReport(List<PlacementCoverage> results) {

        tableModel.setRowCount(0);

        for (PlacementCoverage p : results) {
            tableModel.addRow(new Object[]{
                p.productCode,
                p.productName,
                p.category,
                p.unit,
                p.productState,
                p.placementLineCount,
                p.receivingStoreCount,
                p.totalQuantityPlaced
            });
        }

        if (results.isEmpty()) {
            showMessage("No products match the selected report filters.");
        }
    }

    public void clearFilters() {

        startDateField.setText("2024-11-01");
        endDateField.setText("2026-10-31");
        productCodeField.setText("");
        storeNoField.setText("");
        categoryBox.setSelectedIndex(0);
        minimumLinesSpinner.setValue(0);

        tableModel.setRowCount(0);
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public void closeWindow() {
        dispose();
    }
}

