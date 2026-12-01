
package view;

import model.StoreModel;
import model.StoreModel.Store;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.time.LocalDate;

public class StoreView extends JFrame {

    private JTextField storeNoField = new JTextField();
    private JTextField storeNameField = new JTextField();
    private JTextField addressField = new JTextField();
    private JTextField cityCodeField = new JTextField();
    private JTextField cityNameField = new JTextField();
    private JTextField contactField = new JTextField();
    private JTextField phoneField = new JTextField();
    private JTextField regDateField = new JTextField();
    private JComboBox<String> stateBox =
            new JComboBox<>(new String[]{"Active", "OnHold", "Closed"});
    private JTextField searchField = new JTextField();

    private JButton addButton = new JButton("Add Store");
    private JButton updateButton = new JButton("Update Store");
    private JButton deleteButton = new JButton("Delete Store");
    private JButton clearButton = new JButton("Clear");
    private JButton searchButton = new JButton("Search");
    private JButton refreshButton = new JButton("Refresh");
    private JButton backButton = new JButton("Back");

    private DefaultTableModel tableModel;
    private JTable storeTable;

    public StoreView() {

        setTitle("Store Management");
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        root.setBackground(new Color(241, 246, 249));

        JLabel title = new JLabel("STORE MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 23));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(backButton, BorderLayout.EAST);

        root.add(top, BorderLayout.NORTH);

        // FORM
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 9));
        form.setBorder(BorderFactory.createTitledBorder("Store Details"));
        form.setBackground(Color.WHITE);

        addField(form, "Store Number:", storeNoField);
        addField(form, "Store Name:", storeNameField);
        addField(form, "Address:", addressField);
        addField(form, "City Code:", cityCodeField);
        addField(form, "City Name:", cityNameField);
        addField(form, "Contact:", contactField);
        addField(form, "Phone (optional):", phoneField);
        addField(form, "Registration Date (YYYY-MM-DD):", regDateField);
        addField(form, "Store Status:", stateBox);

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

        // TABLE
        String[] columns = {
                "Store No.", "Store Name", "Address",
                "City Code", "City Name", "Contact",
                "Phone", "Registration Date", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        storeTable = new JTable(tableModel);
        storeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        storeTable.setRowHeight(25);

        JScrollPane scroll = new JScrollPane(storeTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Registered Stores"));

        // SEARCH
        JPanel searchPanel = new JPanel(new BorderLayout(8, 8));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel searchButtons = new JPanel(new GridLayout(1, 2, 5, 5));
        searchButtons.setOpaque(false);
        searchButtons.add(searchButton);
        searchButtons.add(refreshButton);

        searchPanel.add(searchButtons, BorderLayout.EAST);

        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.setOpaque(false);
        right.add(searchPanel, BorderLayout.NORTH);
        right.add(scroll, BorderLayout.CENTER);

        root.add(left, BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void addField(JPanel panel, String label, Component field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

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

    public void displayStores(
            java.util.List<Store> stores) {

        tableModel.setRowCount(0);

        for (Store s : stores) {
            tableModel.addRow(new Object[]{
                    s.storeNo, s.storeName, s.address,
                    s.cityCode, s.cityName, s.contact,
                    s.phone, s.regDate, s.storeState
            });
        }
    }

    public void addTableSelectionListener(
            javax.swing.event.ListSelectionListener listener) {
        storeTable.getSelectionModel()
                .addListSelectionListener(listener);
    }

    public Store getStoreInput() {

        String phone = phoneField.getText().trim();

        return new Store(
                storeNoField.getText().trim(),
                storeNameField.getText().trim(),
                addressField.getText().trim(),
                cityCodeField.getText().trim(),
                cityNameField.getText().trim(),
                contactField.getText().trim(),
                phone.isEmpty() ? null : phone,
                LocalDate.parse(regDateField.getText().trim()),
                (String) stateBox.getSelectedItem()
        );
    }

    public String getStoreNo() {
        return storeNoField.getText().trim();
    }

    public String getSearchKeyword() {
        return searchField.getText().trim();
    }

    public void setStoreFields(Store s) {
        storeNoField.setText(s.storeNo);
        storeNameField.setText(s.storeName);
        addressField.setText(s.address);
        cityCodeField.setText(s.cityCode);
        cityNameField.setText(s.cityName);
        contactField.setText(s.contact);
        phoneField.setText(s.phone == null ? "" : s.phone);
        regDateField.setText(s.regDate.toString());
        stateBox.setSelectedItem(s.storeState);
        storeNoField.setEditable(false);
    }

    public void clearFields() {
        storeNoField.setText("");
        storeNameField.setText("");
        addressField.setText("");
        cityCodeField.setText("");
        cityNameField.setText("");
        contactField.setText("");
        phoneField.setText("");
        regDateField.setText("");
        stateBox.setSelectedIndex(0);
        storeNoField.setEditable(true);
        storeTable.clearSelection();
    }

    public int getSelectedRow() {
        return storeTable.getSelectedRow();
    }

    public String getSelectedStoreNo() {
        int row = storeTable.getSelectedRow();

        if (row < 0) return null;

        return tableModel.getValueAt(row, 0).toString();
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public boolean confirmDelete() {
        return JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this store?",
                "Confirm Delete",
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

    public void setStoreNoEditable(boolean editable) {
        storeNoField.setEditable(editable);
    }
}
