
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PlacementView extends JFrame {

    public JComboBox<Object> storeBox = new JComboBox<>();
    public JComboBox<Object> productBox = new JComboBox<>();

    public JTextField placeNoField = new JTextField(15);
    public JTextField deliveryRefField = new JTextField(15);
    public JTextField dateField = new JTextField(15);
    public JTextField quantityField = new JTextField(15);
    public JTextField priceField = new JTextField(15);
    public JTextField commissionField = new JTextField(15);
    public JTextField dueDaysField = new JTextField(15);
    public JTextArea remarksArea = new JTextArea(3, 20);

    public JTextField searchField = new JTextField(20);
    public JTextField startDateField = new JTextField(10);
    public JTextField endDateField = new JTextField(10);

    public JButton addButton = new JButton("Add");
    public JButton updateButton = new JButton("Update");
    public JButton deleteButton = new JButton("Delete");
    public JButton clearButton = new JButton("Clear");
    public JButton historyButton = new JButton("Movement History");
    public JButton searchButton = new JButton("Search");
    public JButton refreshButton = new JButton("Refresh");
    public JButton backButton = new JButton("Back");

    public DefaultTableModel tableModel;
    public JTable placementTable;

    public PlacementView() {
        setTitle("Placement Management");
        setSize(1250, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("PLACEMENT MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(0, 4, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Placement Details"));

        formPanel.add(new JLabel("Placement Reference:"));
        formPanel.add(placeNoField);

        formPanel.add(new JLabel("Delivery Reference:"));
        formPanel.add(deliveryRefField);

        formPanel.add(new JLabel("Store:"));
        formPanel.add(storeBox);

        formPanel.add(new JLabel("Product:"));
        formPanel.add(productBox);

        formPanel.add(new JLabel("Placement Date (YYYY-MM-DD):"));
        formPanel.add(dateField);

        formPanel.add(new JLabel("Quantity:"));
        formPanel.add(quantityField);

        formPanel.add(new JLabel("Reference Price:"));
        formPanel.add(priceField);

        formPanel.add(new JLabel("Commission Rate (%):"));
        formPanel.add(commissionField);

        formPanel.add(new JLabel("Due Days:"));
        formPanel.add(dueDaysField);

        formPanel.add(new JLabel("Remarks:"));
        formPanel.add(new JScrollPane(remarksArea));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(clearButton);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchPanel.add(new JLabel("Search Ref / Delivery / Store / Product:"));
        searchPanel.add(searchField);

        searchPanel.add(new JLabel("From (YYYY-MM-DD):"));
        searchPanel.add(startDateField);

        searchPanel.add(new JLabel("To (YYYY-MM-DD):"));
        searchPanel.add(endDateField);

        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.add(buttonPanel, BorderLayout.NORTH);
        controlPanel.add(searchPanel, BorderLayout.SOUTH);

        String[] columns = {
                "Placement Ref", "Delivery Ref", "Store",
                "Product", "Date", "Quantity", "Remaining Qty", "Unit",
                "Reference Price", "Commission (%)", "Due Days", "Remarks"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        placementTable = new JTable(tableModel);
        placementTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScroll = new JScrollPane(placementTable);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(tableScroll, BorderLayout.CENTER);
        bottomPanel.add(backButton, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.NORTH);
        add(bottomPanel, BorderLayout.CENTER);

        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }
}

