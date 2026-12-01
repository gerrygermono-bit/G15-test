
package controller;

import model.MovementModel;
import view.MovementView;

import javax.swing.*;
import java.sql.SQLException;

public class MovementController {

    private MovementModel model;
    private MovementView view;

    public MovementController() {

        model = new MovementModel();
        view = new MovementView();

        loadPlacements();
        loadMovements();

        view.typeBox.addActionListener(e -> updateFields());

        view.refreshButton.addActionListener(e -> {
            view.searchField.setText("");
            view.startDateField.setText("");
            view.endDateField.setText("");
            view.searchDateBasis.setSelectedIndex(0);

            loadPlacements();
            loadMovements();
        });

        view.clearButton.addActionListener(e -> clearFields());
        view.addButton.addActionListener(e -> addMovement());
        view.movementTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedMovement();
            }
        });
        view.updateButton.addActionListener(e -> updateMovement());
        view.deleteButton.addActionListener(e -> deleteMovement());
        view.searchButton.addActionListener(e -> searchMovements());

        view.backButton.addActionListener(e -> view.dispose());

        updateFields();

        view.setVisible(true);
    }

    private void loadPlacements() {
        try {
            view.placementBox.removeAllItems();

            for (MovementModel.PlacementOption p :
                    model.getAvailablePlacements()) {
                view.placementBox.addItem(p);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view, e.getMessage());
        }
    }

    private void loadMovements() {
        try {
            view.tableModel.setRowCount(0);

            for (MovementModel.MovementRow m :
                    model.getAllMovements()) {

                view.tableModel.addRow(new Object[]{
                        m.moveNo,
                        m.placeNo,
                        m.storeName,
                        m.productName,
                        m.movementType,
                        m.eventDate,
                        m.recordDate,
                        m.quantity,
                        m.unit,
                        m.storeRef,
                        m.salePrice,
                        m.saleRef,
                        m.returnReason,
                        m.itemCondition,
                        m.remarks
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view, e.getMessage());
        }
    }

    private void loadSelectedMovement() {
        int selectedRow = view.movementTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        int row = view.movementTable.convertRowIndexToModel(selectedRow);

        view.moveNoField.setText(
                view.tableModel.getValueAt(row, 0).toString()
        );

        view.eventDateField.setText(
                view.tableModel.getValueAt(row, 5).toString()
        );

        view.recordDateField.setText(
                view.tableModel.getValueAt(row, 6).toString()
        );

        view.quantityField.setText(
                view.tableModel.getValueAt(row, 7).toString()
        );

        view.storeRefField.setText(
                view.tableModel.getValueAt(row, 9).toString()
        );

        view.typeBox.setSelectedItem(
                view.tableModel.getValueAt(row, 4).toString()
        );

        String salePrice = view.tableModel.getValueAt(row, 10).toString();
        view.salePriceField.setText(
                salePrice.equals("null") ? "" : salePrice
        );

        Object saleRef = view.tableModel.getValueAt(row, 11);
        view.saleRefField.setText(
                saleRef == null ? "" : saleRef.toString()
        );

        Object returnReason = view.tableModel.getValueAt(row, 12);
        if (returnReason != null) {
            view.returnReasonBox.setSelectedItem(returnReason.toString());
        }

        Object itemCondition = view.tableModel.getValueAt(row, 13);
        if (itemCondition != null) {
            view.itemConditionBox.setSelectedItem(itemCondition.toString());
        }

        Object remarks = view.tableModel.getValueAt(row, 14);
        view.remarksArea.setText(
                remarks == null ? "" : remarks.toString()
        );

        String placeNo = view.tableModel.getValueAt(row, 1).toString();

        for (int i = 0; i < view.placementBox.getItemCount(); i++) {
            MovementModel.PlacementOption option =
                    (MovementModel.PlacementOption) view.placementBox.getItemAt(i);

            if (option.placeNo.equals(placeNo)) {
                view.placementBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void updateFields() {
        boolean isSale =
                "Sale".equals(view.typeBox.getSelectedItem());

        view.salePriceField.setEnabled(isSale);
        view.saleRefField.setEnabled(isSale);

        view.returnReasonBox.setEnabled(!isSale);
        view.itemConditionBox.setEnabled(!isSale);
    }

    private void clearFields() {
        view.movementTable.clearSelection();
        view.moveNoField.setText("");
        view.eventDateField.setText("");
        view.recordDateField.setText("");
        view.quantityField.setText("");
        view.storeRefField.setText("");
        view.salePriceField.setText("");
        view.saleRefField.setText("");
        view.remarksArea.setText("");

        view.typeBox.setSelectedIndex(0);
        view.returnReasonBox.setSelectedIndex(0);
        view.itemConditionBox.setSelectedIndex(0);
        view.placementBox.setSelectedIndex(-1);

        updateFields();
    }


    private void addMovement() {
        try {
            MovementModel.PlacementOption selected =
                    (MovementModel.PlacementOption) view.placementBox.getSelectedItem();

            if (selected == null) {
                JOptionPane.showMessageDialog(view,
                        "Please select a placement.");
                return;
            }

            String movementType =
                    (String) view.typeBox.getSelectedItem();

            model.addMovement(
                    view.moveNoField.getText().trim(),
                    selected.placeNo,
                    movementType,
                    view.eventDateField.getText().trim(),
                    view.recordDateField.getText().trim(),
                    view.quantityField.getText().trim(),
                    view.storeRefField.getText().trim(),
                    view.salePriceField.getText().trim(),
                    view.saleRefField.getText().trim(),
                    (String) view.returnReasonBox.getSelectedItem(),
                    (String) view.itemConditionBox.getSelectedItem(),
                    view.remarksArea.getText().trim()
            );

            JOptionPane.showMessageDialog(view,
                    movementType + " recorded successfully!");

            clearFields();
            loadPlacements();
            loadMovements();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view,
                    e.getMessage(),
                    "Movement Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateMovement() {
        try {
            MovementModel.PlacementOption selected =
                    (MovementModel.PlacementOption)
                            view.placementBox.getSelectedItem();

            if (selected == null) {
                JOptionPane.showMessageDialog(view,
                        "Please select a placement.");
                return;
            }

            String moveNo = view.moveNoField.getText().trim();

            if (moveNo.isBlank()) {
                JOptionPane.showMessageDialog(view,
                        "Select a movement from the table first.");
                return;
            }

            String movementType =
                    (String) view.typeBox.getSelectedItem();

            model.updateMovement(
                    moveNo,
                    selected.placeNo,
                    movementType,
                    view.eventDateField.getText().trim(),
                    view.recordDateField.getText().trim(),
                    view.quantityField.getText().trim(),
                    view.storeRefField.getText().trim(),
                    view.salePriceField.getText().trim(),
                    view.saleRefField.getText().trim(),
                    (String) view.returnReasonBox.getSelectedItem(),
                    (String) view.itemConditionBox.getSelectedItem(),
                    view.remarksArea.getText().trim()
            );

            JOptionPane.showMessageDialog(view,
                    "Movement updated successfully!");

            clearFields();
            loadPlacements();
            loadMovements();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view,
                    e.getMessage(),
                    "Update Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteMovement() {
        try {
            String moveNo = view.moveNoField.getText().trim();

            if (moveNo.isBlank()) {
                JOptionPane.showMessageDialog(view,
                        "Select a movement from the table first.");
                return;
            }

            int confirmation = JOptionPane.showConfirmDialog(
                    view,
                    "Are you sure you want to delete movement "
                            + moveNo + "?",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            model.deleteMovement(moveNo);

            JOptionPane.showMessageDialog(view,
                    "Movement deleted successfully!");

            clearFields();
            loadPlacements();
            loadMovements();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view,
                    e.getMessage(),
                    "Delete Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }


    private void searchMovements() {
        try {
            String keyword = view.searchField.getText().trim();

            String dateBasis =
                    (String) view.searchDateBasis.getSelectedItem();

            String startDate = view.startDateField.getText().trim();
            String endDate = view.endDateField.getText().trim();

            java.util.List<MovementModel.MovementRow> results =
                    model.searchMovements(
                            keyword, dateBasis, startDate, endDate
                    );

            view.tableModel.setRowCount(0);

            for (MovementModel.MovementRow m : results) {
                view.tableModel.addRow(new Object[]{
                        m.moveNo,
                        m.placeNo,
                        m.storeName,
                        m.productName,
                        m.movementType,
                        m.eventDate,
                        m.recordDate,
                        m.quantity,
                        m.unit,
                        m.storeRef,
                        m.salePrice,
                        m.saleRef,
                        m.returnReason,
                        m.itemCondition,
                        m.remarks
                });
            }

            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(
                        view, "No matching movements found."
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    view,
                    e.getMessage(),
                    "Search Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

}
