package view;

import model.ProductModel;
import model.ProductModel.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ProductView extends JFrame {

    private JTextField prodCodeField = new JTextField();
    private JTextField prodNameField = new JTextField();
    private JComboBox<String> categoryBox =
            new JComboBox<>(new String[]{
                    "Stationery", "Homeware",
                    "Accessories", "Giftware"
            });

    private JComboBox<String> unitBox =
            new JComboBox<>(new String[]{"Piece", "Pack"});

    private JTextField listPriceField = new JTextField();

    private JComboBox<String> stateBox =
            new JComboBox<>(new String[]{
                    "Active", "Discontinued"
            });

    private JTextField regDateField = new JTextField();
    private JTextField searchField = new JTextField();

    private JButton addButton = new JButton("Add Product");
    private JButton updateButton = new JButton("Update Product");
    private JButton deleteButton = new JButton("Delete Product");
    private JButton clearButton = new JButton("Clear");
    private JButton searchButton = new JButton("Search");
    private JButton refreshButton = new JButton("Refresh");
    private JButton backButton = new JButton("Back");

    private DefaultTableModel tableModel;
    private JTable productTable;

    private DefaultTableModel placementTableModel;
    private JTable placementTable;

    public ProductView() {

        setTitle("Product Management");
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );
        root.setBackground(new Color(241, 246, 249));

        JLabel title = new JLabel("PRODUCT MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 23));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(backButton, BorderLayout.EAST);

        root.add(top, BorderLayout.NORTH);

        // PRODUCT FORM
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 9));
        form.setBorder(
                BorderFactory.createTitledBorder("Product Details")
        );
        form.setBackground(Color.WHITE);

        addField(form, "Product Code:", prodCodeField);
        addField(form, "Product Name:", prodNameField);
        addField(form, "Category:", categoryBox);
        addField(form, "Unit:", unitBox);
        addField(form, "List Price:", listPriceField);
        addField(form, "Product Status:", stateBox);
        addField(form, "Registration Date (YYYY-MM-DD):", regDateField);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setOpaque(false);
        left.add(form, BorderLayout.CENTER);
        left.add(buttons, BorderLayout.SOUTH);
        left.setPreferredSize(new Dimension(390, 500));

        // PRODUCT TABLE
        String[] columns = {
                "Product Code",
                "Product Name",
                "Category",
                "Unit",
                "List Price",
                "Status",
                "Registration Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        productTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        productTable.setRowHeight(25);

        JScrollPane scroll = new JScrollPane(productTable);
        scroll.setBorder(
                BorderFactory.createTitledBorder("Registered Products")
        );

        // SEARCH
        JPanel searchPanel =
                new JPanel(new BorderLayout(8, 8));

        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel searchButtons = new JPanel(
                new GridLayout(1, 2, 5, 5)
        );

        searchButtons.setOpaque(false);
        searchButtons.add(searchButton);
        searchButtons.add(refreshButton);

        searchPanel.add(searchButtons, BorderLayout.EAST);

        // PLACEMENT REFERENCES TABLE
        String[] placementColumns = {
                "Placement No.",
                "Delivery Ref.",
                "Store No.",
                "Placement Date",
                "Quantity",
                "Reference Price"
        };

        placementTableModel =
            new DefaultTableModel(placementColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        placementTable = new JTable(placementTableModel);
        placementTable.setRowHeight(25);

        JScrollPane placementScroll = new JScrollPane(placementTable);
        placementScroll.setBorder(
            BorderFactory.createTitledBorder("Product Placement References")
    );

        // RIGHT SIDE
        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.setOpaque(false);

        JPanel tables = new JPanel(new GridLayout(2, 1, 8, 8));
        tables.setOpaque(false);
        tables.add(scroll);
        tables.add(placementScroll);

        right.add(searchPanel, BorderLayout.NORTH);
        right.add(tables, BorderLayout.CENTER);

        root.add(left, BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void addField(
            JPanel panel, String label, Component field) {

        panel.add(new JLabel(label));
        panel.add(field);
    }

    // Connect buttons to controller
    public void addActionListeners(ActionListener listener) {

        addButton.setActionCommand("Add");
        updateButton.setActionCommand("Update");
        deleteButton.setActionCommand("Delete");
        clearButton.setActionCommand("Clear");
        searchButton.setActionCommand("Search");
        refreshButton.setActionCommand("Refresh");
        backButton.setActionCommand("Back");

        addButton.addActionListener(listener);
        updateButton.addActionListener(listener);
        deleteButton.addActionListener(listener);
        clearButton.addActionListener(listener);
        searchButton.addActionListener(listener);
        refreshButton.addActionListener(listener);
        backButton.addActionListener(listener);
    }

    // Display products in table
    public void displayProducts(List<Product> products) {

        tableModel.setRowCount(0);

        for (Product p : products) {
            tableModel.addRow(new Object[]{
                    p.prodCode,
                    p.prodName,
                    p.category,
                    p.unit,
                    p.listPrice,
                    p.prodState,
                    p.regDate
            });
        }
    }

    // Listen for selected table rows
    public void addTableSelectionListener(
            javax.swing.event.ListSelectionListener listener) {

        productTable.getSelectionModel()
                .addListSelectionListener(listener);
    }

    // Get product information from form
    public Product getProductInput() {

        return new Product(
                prodCodeField.getText().trim(),
                prodNameField.getText().trim(),
                (String) categoryBox.getSelectedItem(),
                (String) unitBox.getSelectedItem(),
                new BigDecimal(listPriceField.getText().trim()),
                (String) stateBox.getSelectedItem(),
                LocalDate.parse(regDateField.getText().trim())
        );
    }

    public String getSearchKeyword() {
        return searchField.getText().trim();
    }

    public String getSelectedProductCode() {

        int row = productTable.getSelectedRow();

        if (row < 0) return null;

        return tableModel.getValueAt(row, 0).toString();
    }

    // Load selected product into form
    public void setProductFields(Product p) {

        prodCodeField.setText(p.prodCode);
        prodNameField.setText(p.prodName);
        categoryBox.setSelectedItem(p.category);
        unitBox.setSelectedItem(p.unit);
        listPriceField.setText(p.listPrice.toString());
        stateBox.setSelectedItem(p.prodState);
        regDateField.setText(p.regDate.toString());

        prodCodeField.setEditable(false);
    }

    // Clear form
    public void clearFields() {

        prodCodeField.setText("");
        prodNameField.setText("");
        categoryBox.setSelectedIndex(0);
        unitBox.setSelectedIndex(0);
        listPriceField.setText("");
        stateBox.setSelectedIndex(0);
        regDateField.setText("");

        prodCodeField.setEditable(true);
        productTable.clearSelection();
        placementTableModel.setRowCount(0);
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public boolean confirmDelete() {

        return JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this product?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION;
    }

    public boolean confirmDiscontinue() {

        return JOptionPane.showConfirmDialog(
                this,
                "This product has placement history. " +
                "Would you like to discontinue it instead?",
                "Discontinue Product",
                JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION;
    }

    public void setUpdateEnabled(boolean enabled) {
        updateButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
    }

    public void setAddEnabled(boolean enabled) {
        addButton.setEnabled(enabled);
    }

    public void setProductCodeEditable(boolean editable) {
        prodCodeField.setEditable(editable);
    }

    public void displayPlacements(
        List<ProductModel.Placement> placements) {

        placementTableModel.setRowCount(0);

        for (ProductModel.Placement p : placements) {
            placementTableModel.addRow(new Object[]{
                    p.placeNo,
                    p.deliveryRef,
                    p.storeNo,
                    p.placementDate,
                    p.quantity,
                p.referencePrice
            });
        }
    }
}
