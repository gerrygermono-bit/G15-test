package controller;

import model.ProductModel;
import model.ProductModel.Product;
import view.ProductView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

public class ProductController
        implements ActionListener, ListSelectionListener {

    private final ProductView view;
    private final ProductModel model;

    public ProductController(ProductView view, ProductModel model) {

        this.view = view;
        this.model = model;

        view.addActionListeners(this);
        view.addTableSelectionListener(this);

        view.setUpdateEnabled(false);

        loadProducts();
    }

    // Load all products
    private void loadProducts() {
        try {
            view.displayProducts(model.getAllProducts());
        } catch (SQLException e) {
            view.showMessage("Unable to load products: " + e.getMessage());
        }
    }

    // Handle button clicks
    @Override
    public void actionPerformed(ActionEvent e) {

        String command = e.getActionCommand();

        switch (command) {

            case "Add":
                addProduct();
                break;

            case "Update":
                updateProduct();
                break;

            case "Delete":
                deleteProduct();
                break;

            case "Search":
                searchProducts();
                break;

            case "Refresh":
                loadProducts();
                view.clearFields();
                view.setUpdateEnabled(false);
                view.setAddEnabled(true);
                break;

            case "Clear":
                view.clearFields();
                view.setUpdateEnabled(false);
                view.setAddEnabled(true);
                break;

            case "Back":
                view.dispose();
                break;
        }
    }

    // Add product
    private void addProduct() {

        try {
            Product product = view.getProductInput();

            if (!validateProduct(product)) return;

            model.addProduct(product);

            view.showMessage("Product successfully added!");

            view.clearFields();
            loadProducts();

        } catch (IllegalArgumentException e) {
            view.showMessage("Invalid input. Check the price and date.");
        } catch (SQLException e) {
            view.showMessage("Unable to add product: " + e.getMessage());
        }
    }

    // Update product
    private void updateProduct() {

        try {
            Product product = view.getProductInput();

            if (!validateProduct(product)) return;

            Product existing = model.getProduct(product.prodCode);

            if (existing == null) {
                view.showMessage("Product no longer exists.");
                loadProducts();
                return;
            }

            // Prevent changing the registered unit if placements exist
            if (!existing.unit.equals(product.unit)
                    && model.hasPlacements(product.prodCode)) {

                view.showMessage(
                    "The registered unit cannot be changed because this product has placement history."
                );
                return;
            }

            model.updateProduct(product);

            view.showMessage("Product successfully updated!");

            view.clearFields();
            view.setUpdateEnabled(false);
            view.setAddEnabled(true);
            loadProducts();

        } catch (IllegalArgumentException e) {
            view.showMessage("Invalid input. Check the price and date.");
        } catch (SQLException e) {
            view.showMessage("Unable to update product: " + e.getMessage());
        }
    }

    // Delete or discontinue product
    private void deleteProduct() {

        String productCode = view.getSelectedProductCode();

        if (productCode == null) {
            view.showMessage("Please select a product first.");
            return;
        }

        try {

            if (model.hasPlacements(productCode)) {

                if (!view.confirmDiscontinue()) return;

                model.discontinueProduct(productCode);

                view.showMessage(
                    "Product discontinued. Its placement history was preserved."
                );

            } else {

                if (!view.confirmDelete()) return;

                model.deleteProduct(productCode);

                view.showMessage("Product successfully deleted!");
            }

            view.clearFields();
            view.setUpdateEnabled(false);
            view.setAddEnabled(true);
            loadProducts();

        } catch (SQLException e) {
            view.showMessage("Unable to delete or discontinue product: "
                    + e.getMessage());
        }
    }

    // Search products
    private void searchProducts() {

        try {
            String keyword = view.getSearchKeyword();

            if (keyword.isEmpty()) {
                loadProducts();
                return;
            }

            view.displayProducts(model.searchProducts(keyword));

        } catch (SQLException e) {
            view.showMessage("Search failed: " + e.getMessage());
        }
    }

    // Validate required fields
    private boolean validateProduct(Product product) {

        if (product.prodCode.isBlank()
                || product.prodName.isBlank()
                || product.category == null
                || product.unit == null
                || product.listPrice == null
                || product.listPrice.signum() <= 0
                || product.prodState == null
                || product.regDate == null) {

            view.showMessage("Please complete all required fields with valid values.");
            return false;
        }

        return true;
    }

    // Load selected product into the form
    @Override
    public void valueChanged(ListSelectionEvent e) {

        if (e.getValueIsAdjusting()) return;

        String productCode = view.getSelectedProductCode();

        if (productCode == null) {
            view.displayPlacements(java.util.List.of());
            return;
        }

        try {
            Product product = model.getProduct(productCode);

            if (product != null) {
                view.setProductFields(product);
                view.setUpdateEnabled(true);
                view.setAddEnabled(false);

                // Load placement references for selected product
                view.displayPlacements(
                    model.getPlacementsByProduct(productCode)
            );
        }

        } catch (SQLException ex) {
            view.showMessage(
                "Unable to retrieve product or placements: "
                + ex.getMessage()
            );
        }
    }
}

