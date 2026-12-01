
package controller;

import model.StoreModel;
import model.StoreModel.Store;
import view.StoreView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

public class StoreController
        implements ActionListener, ListSelectionListener {

    private final StoreView view;
    private final StoreModel model;

    public StoreController(StoreView view, StoreModel model) {

        this.view = view;
        this.model = model;

        view.addActionListeners(this);
        view.addTableSelectionListener(this);

        view.setUpdateEnabled(false);

        loadStores();
    }

    // Load all stores
    private void loadStores() {
        try {
            view.displayStores(model.getAllStores());
        } catch (SQLException e) {
            view.showMessage("Unable to load stores: " + e.getMessage());
        }
    }

    // Handle button clicks
    @Override
    public void actionPerformed(ActionEvent e) {

        String command = e.getActionCommand();

        switch (command) {

            case "Add":
                addStore();
                break;

            case "Update":
                updateStore();
                break;

            case "Delete":
                deleteStore();
                break;

            case "Search":
                searchStores();
                break;

            case "Refresh":
                loadStores();
                view.clearFields();
                view.setUpdateEnabled(false);
                break;

            case "Clear":
                view.clearFields();
                view.setUpdateEnabled(false);
                break;

            case "Back":
                view.dispose();
                break;
        }
    }

    // Add store
    private void addStore() {

        try {
            Store store = view.getStoreInput();

            if (!validateStore(store)) return;

            model.addStore(store);

            view.showMessage("Store successfully added!");

            view.clearFields();
            loadStores();

        } catch (IllegalArgumentException e) {
            view.showMessage("Invalid date. Use YYYY-MM-DD.");
        } catch (SQLException e) {
            view.showMessage("Unable to add store: " + e.getMessage());
        }
    }

    // Update store
    private void updateStore() {

        try {
            Store store = view.getStoreInput();

            if (!validateStore(store)) return;

            model.updateStore(store);

            view.showMessage("Store successfully updated!");

            view.clearFields();
            view.setUpdateEnabled(false);
            loadStores();

        } catch (IllegalArgumentException e) {
            view.showMessage("Invalid date. Use YYYY-MM-DD.");
        } catch (SQLException e) {
            view.showMessage("Unable to update store: " + e.getMessage());
        }
    }

    // Delete store
    private void deleteStore() {

        String storeNo = view.getSelectedStoreNo();

        if (storeNo == null) {
            view.showMessage("Please select a store first.");
            return;
        }

        if (!view.confirmDelete()) return;

        try {
            model.deleteStore(storeNo);

            view.showMessage("Store successfully deleted!");

            view.clearFields();
            view.setUpdateEnabled(false);
            loadStores();

        } catch (SQLException e) {
            view.showMessage("Unable to delete store: " + e.getMessage());
        }
    }

    // Search stores
    private void searchStores() {

        try {
            String keyword = view.getSearchKeyword();

            if (keyword.isEmpty()) {
                loadStores();
                return;
            }

            view.displayStores(model.searchStores(keyword));

        } catch (SQLException e) {
            view.showMessage("Search failed: " + e.getMessage());
        }
    }

    // Validate required fields
    private boolean validateStore(Store store) {

        if (store.storeNo.isBlank()
                || store.storeName.isBlank()
                || store.address.isBlank()
                || store.cityCode.isBlank()
                || store.cityName.isBlank()
                || store.contact.isBlank()
                || store.regDate == null
                || store.storeState == null) {

            view.showMessage("Please complete all required fields.");
            return false;
        }

        return true;
    }

    // Load selected store into the form
    @Override
    public void valueChanged(ListSelectionEvent e) {

        if (e.getValueIsAdjusting()) return;

        String storeNo = view.getSelectedStoreNo();

        if (storeNo == null) {
            return;
        }

        try {
            Store store = model.getStore(storeNo);

            if (store != null) {
                view.setStoreFields(store);
                view.setUpdateEnabled(true);
                view.setAddEnabled(false);
            }

        } catch (SQLException ex) {
            view.showMessage("Unable to retrieve store: " + ex.getMessage());
        }
    }
}
