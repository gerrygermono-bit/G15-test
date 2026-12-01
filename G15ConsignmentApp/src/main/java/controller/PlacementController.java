
package controller;

import model.PlacementModel;
import model.PlacementModel.PlacementRow;
import model.PlacementModel.StoreOption;
import model.PlacementModel.ProductOption;
import view.PlacementView;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class PlacementController {

    private final PlacementModel model;
    private final PlacementView view;

    public PlacementController() {
        model = new PlacementModel();
        view = new PlacementView();

        loadStores();
        loadProducts();
        loadPlacements();

        view.refreshButton.addActionListener(e -> loadPlacements());

        view.clearButton.addActionListener(e -> clearFields());

        view.addButton.addActionListener(e -> addPlacement());

        view.historyButton.addActionListener(e -> showMovementHistory());

        view.updateButton.addActionListener(e -> updatePlacement());

        view.deleteButton.addActionListener(e -> deletePlacement());

        view.searchButton.addActionListener(e -> searchPlacements());

        view.backButton.addActionListener(e -> view.dispose());

        view.placementTable.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        loadSelectedPlacement();
                    }
                });

        view.setVisible(true);
    }

    private void loadStores() {
        try {
            List<StoreOption> stores = model.getStores();

            view.storeBox.removeAllItems();

            for (StoreOption store : stores) {
                view.storeBox.addItem(store);
            }

        } catch (SQLException e) {
            showError("Could not load stores: " + e.getMessage());
        }
    }

    private void loadProducts() {
        try {
            List<ProductOption> products = model.getProducts();

            view.productBox.removeAllItems();

            for (ProductOption product : products) {
                view.productBox.addItem(product);
            }

        } catch (SQLException e) {
            showError("Could not load products: " + e.getMessage());
        }
    }

    private void loadPlacements() {
        try {
            List<PlacementRow> placements = model.getAllPlacements();

            view.tableModel.setRowCount(0);

            for (PlacementRow p : placements) {
                view.tableModel.addRow(new Object[]{
                        p.placeNo,
                        p.deliveryRef,
                        p.storeName,
                        p.productName,
                        p.date,
                        p.quantity,
                        p.remainingQuantity,
                        p.unit,
                        p.referencePrice,
                        p.commission,
                        p.dueDays,
                        p.remarks
                });
            }

        } catch (SQLException e) {
            showError("Could not load placements: " + e.getMessage());
        }
    }

    private void loadSelectedPlacement() {
        int row = view.placementTable.getSelectedRow();

        if (row < 0) {
            return;
        }

        view.placeNoField.setText(
                view.tableModel.getValueAt(row, 0).toString());

        view.deliveryRefField.setText(
                view.tableModel.getValueAt(row, 1).toString());

        String selectedStoreName =
                view.tableModel.getValueAt(row, 2).toString();

        String selectedProductName =
                view.tableModel.getValueAt(row, 3).toString();

        for (int i = 0; i < view.storeBox.getItemCount(); i++) {
            StoreOption store = (StoreOption) view.storeBox.getItemAt(i);

            if (store.storeName.equals(selectedStoreName)) {
                view.storeBox.setSelectedIndex(i);
                break;
            }
        }

        for (int i = 0; i < view.productBox.getItemCount(); i++) {
            ProductOption product = (ProductOption) view.productBox.getItemAt(i);

            if (product.productName.equals(selectedProductName)) {
                view.productBox.setSelectedIndex(i);
                break;
            }
        }

        view.dateField.setText(
                view.tableModel.getValueAt(row, 4).toString());

        view.quantityField.setText(
                view.tableModel.getValueAt(row, 5).toString());

        view.priceField.setText(
                view.tableModel.getValueAt(row, 8).toString());

        view.commissionField.setText(
                view.tableModel.getValueAt(row, 9).toString());

        view.dueDaysField.setText(
                view.tableModel.getValueAt(row, 10).toString());

        Object remarks = view.tableModel.getValueAt(row, 11);
        view.remarksArea.setText(remarks == null ? "" : remarks.toString());


        view.updateButton.setEnabled(true);
        view.deleteButton.setEnabled(true);
        view.addButton.setEnabled(false);
    }

    private void clearFields() {
        view.placeNoField.setText("");
        view.deliveryRefField.setText("");
        view.dateField.setText("");
        view.quantityField.setText("");
        view.priceField.setText("");
        view.commissionField.setText("");
        view.dueDaysField.setText("");
        view.remarksArea.setText("");

        view.placementTable.clearSelection();

        view.addButton.setEnabled(true);
        view.updateButton.setEnabled(false);
        view.deleteButton.setEnabled(false);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                view,
                message,
                "Placement Management",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void addPlacement() {
        try {
            if (view.storeBox.getSelectedItem() == null
                    || view.productBox.getSelectedItem() == null) {
                throw new IllegalArgumentException("Please select a store and product.");
            }

            StoreOption store = (StoreOption) view.storeBox.getSelectedItem();
            ProductOption product = (ProductOption) view.productBox.getSelectedItem();

            model.addPlacement(
                    view.placeNoField.getText(),
                    view.deliveryRefField.getText(),
                    store.storeNo,
                    product.productCode,
                    view.dateField.getText(),
                    view.quantityField.getText(),
                    view.priceField.getText(),
                    view.commissionField.getText(),
                    view.dueDaysField.getText(),
                    view.remarksArea.getText()
            );

            JOptionPane.showMessageDialog(view, "Placement added successfully!");
            clearFields();
            loadPlacements();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    view,
                    e.getMessage(),
                    "Unable to Add Placement",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void updatePlacement() {
        int row = view.placementTable.getSelectedRow();

        if (row < 0) {
            showError("Please select a placement first.");
            return;
        }

        String originalPlaceNo =
                view.tableModel.getValueAt(row, 0).toString();

        StoreOption store = (StoreOption) view.storeBox.getSelectedItem();
        ProductOption product = (ProductOption) view.productBox.getSelectedItem();

        if (store == null || product == null) {
            showError("Please select a store and product.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Update placement " + originalPlaceNo + "?",
                "Confirm Update",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            model.updatePlacement(
                    originalPlaceNo,
                    view.deliveryRefField.getText(),
                    store.storeNo,
                    product.productCode,
                    view.dateField.getText(),
                    view.quantityField.getText(),
                    view.priceField.getText(),
                    view.commissionField.getText(),
                    view.dueDaysField.getText(),
                    view.remarksArea.getText()
            );

            JOptionPane.showMessageDialog(view, "Placement updated successfully!");
            clearFields();
            loadPlacements();

        } catch (Exception e) {
            showError("Unable to update placement: " + e.getMessage());
        }
    }

    private void deletePlacement() {
        int row = view.placementTable.getSelectedRow();

        if (row < 0) {
            showError("Please select a placement to delete.");
            return;
        }

        String placeNo = view.tableModel.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to delete placement " + placeNo + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            model.deletePlacement(placeNo);

            JOptionPane.showMessageDialog(view, "Placement deleted successfully!");

            clearFields();
            loadPlacements();

        } catch (Exception e) {
            showError("Unable to delete placement: " + e.getMessage());
        }
    }

    private void searchPlacements() {
        try {
            String keyword = view.searchField.getText();
            String startDate = view.startDateField.getText();
            String endDate = view.endDateField.getText();

            List<PlacementModel.PlacementRow> results =
                    model.searchPlacements(keyword, startDate, endDate);

            view.tableModel.setRowCount(0);

            for (PlacementModel.PlacementRow p : results) {
                view.tableModel.addRow(new Object[]{
                        p.placeNo,
                        p.deliveryRef,
                        p.storeName,
                        p.productName,
                        p.date,
                        p.quantity,
                        p.remainingQuantity,
                        p.unit,
                        p.referencePrice,
                        p.commission,
                        p.dueDays,
                        p.remarks
                });
            }

            view.placementTable.clearSelection();
            view.updateButton.setEnabled(false);
            view.deleteButton.setEnabled(false);
            view.addButton.setEnabled(true);

            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(view, "No matching placements found.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, e.getMessage());
        }
    }


    private void showMovementHistory() {
        int selectedRow = view.placementTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    view,
                    "Please select a placement first."
            );
            return;
        }

        selectedRow = view.placementTable.convertRowIndexToModel(selectedRow);

        String placeNo = view.tableModel.getValueAt(selectedRow, 0).toString();

        try {
            List<Object[]> history = model.getMovementHistory(placeNo);

            String[] columns = {
                    "Movement Ref", "Type", "Event Date", "Record Date",
                    "Quantity", "Store Ref", "Sale Price", "Sale Ref",
                    "Return Reason", "Item Condition", "Remarks"
            };

            DefaultTableModel historyModel =
                    new DefaultTableModel(columns, 0) {
                        @Override
                        public boolean isCellEditable(int row, int column) {
                            return false;
                        }
                    };

            for (Object[] movement : history) {
                historyModel.addRow(movement);
            }

            JTable historyTable = new JTable(historyModel);
            JScrollPane scrollPane = new JScrollPane(historyTable);
            scrollPane.setPreferredSize(new Dimension(950, 300));

            JOptionPane.showMessageDialog(
                    view,
                    scrollPane,
                    "Movement History - " + placeNo,
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    view,
                    "Error loading movement history: " + e.getMessage()
            );
        }
    }
}

