
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MovementView extends JFrame {

    public JTextField moveNoField = new JTextField(15);
    public JComboBox<Object> placementBox = new JComboBox<>();

    public JComboBox<String> typeBox =
            new JComboBox<>(new String[]{"Sale", "Return"});

    public JTextField eventDateField = new JTextField(12);
    public JTextField recordDateField = new JTextField(12);
    public JTextField quantityField = new JTextField(10);
    public JTextField storeRefField = new JTextField(15);

    public JTextField salePriceField = new JTextField(10);
    public JTextField saleRefField = new JTextField(15);

    public JComboBox<String> returnReasonBox =
            new JComboBox<>(new String[]{
                    "Unsold", "Damaged", "StoreClosure", "Other"
            });

    public JComboBox<String> itemConditionBox =
            new JComboBox<>(new String[]{
                    "Saleable", "Damaged", "ForReview"
            });

    public JTextArea remarksArea = new JTextArea(3, 20);

    public JTextField searchField = new JTextField(15);
    public JComboBox<String> searchDateBasis =
            new JComboBox<>(new String[]{"Event Date", "Recording Date"});

    public JTextField startDateField = new JTextField(10);
    public JTextField endDateField = new JTextField(10);

    public JButton addButton = new JButton("Add");
    public JButton updateButton = new JButton("Update");
    public JButton deleteButton = new JButton("Delete");
    public JButton clearButton = new JButton("Clear");
    public JButton searchButton = new JButton("Search");
    public JButton refreshButton = new JButton("Refresh");
    public JButton backButton = new JButton("Back");

    public DefaultTableModel tableModel;
    public JTable movementTable;

    public MovementView() {

        setTitle("Sales and Returns Management");
        setSize(1350, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel title = new JLabel("SALES AND RETURNS MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(0, 4, 10, 8));
        formPanel.setBorder(
                BorderFactory.createTitledBorder("Movement Details")
        );

        formPanel.add(new JLabel("Movement Reference:"));
        formPanel.add(moveNoField);

        formPanel.add(new JLabel("Placement:"));
        formPanel.add(placementBox);

        formPanel.add(new JLabel("Movement Type:"));
        formPanel.add(typeBox);

        formPanel.add(new JLabel("Event Date (YYYY-MM-DD):"));
        formPanel.add(eventDateField);

        formPanel.add(new JLabel("Recording Date (YYYY-MM-DD):"));
        formPanel.add(recordDateField);

        formPanel.add(new JLabel("Quantity:"));
        formPanel.add(quantityField);

        formPanel.add(new JLabel("Store Reference:"));
        formPanel.add(storeRefField);

        formPanel.add(new JLabel("Sale Price:"));
        formPanel.add(salePriceField);

        formPanel.add(new JLabel("Sale Reference:"));
        formPanel.add(saleRefField);

        formPanel.add(new JLabel("Return Reason:"));
        formPanel.add(returnReasonBox);

        formPanel.add(new JLabel("Item Condition:"));
        formPanel.add(itemConditionBox);

        formPanel.add(new JLabel("Remarks:"));
        formPanel.add(new JScrollPane(remarksArea));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(deleteButton);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchPanel.add(new JLabel("Search Ref / Store / Product:"));
        searchPanel.add(searchField);

        searchPanel.add(new JLabel("Date Basis:"));
        searchPanel.add(searchDateBasis);

        searchPanel.add(new JLabel("From:"));
        searchPanel.add(startDateField);

        searchPanel.add(new JLabel("To:"));
        searchPanel.add(endDateField);

        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.add(buttonPanel, BorderLayout.NORTH);
        controlPanel.add(searchPanel, BorderLayout.SOUTH);

        String[] columns = {
                "Movement Ref", "Placement Ref", "Store",
                "Product", "Type", "Event Date", "Record Date",
                "Quantity", "Unit", "Store Ref", "Sale Price",
                "Sale Ref", "Return Reason", "Item Condition", "Remarks"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        movementTable = new JTable(tableModel);
        movementTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane tableScroll = new JScrollPane(movementTable);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(tableScroll, BorderLayout.CENTER);
        bottomPanel.add(backButton, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.NORTH);
        add(bottomPanel, BorderLayout.CENTER);
    }
}
