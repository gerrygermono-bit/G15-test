package controller;

import model.RemittanceModel;
import model.RemittanceModel.Allocation;
import model.RemittanceModel.ReceiptSummary;
import model.RemittanceModel.SaleOption;
import view.RemittanceView;

import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.format.DateTimeParseException;
import java.util.List;

public class RemittanceController implements ActionListener, ListSelectionListener {
    private final RemittanceView view;
    private final RemittanceModel model;
    private String selectedReceiptNo;
    private int selectedAllocNo;

    public RemittanceController(RemittanceView view, RemittanceModel model) {
        this.view = view;
        this.model = model;
        view.addActionListeners(this);
        view.addReceiptSelectionListener(this);
        view.addAllocationSelectionListener(e -> loadSelectedAllocation(e));
        view.setUpdateEnabled(false);
        loadReceipts();
    }

    private void loadReceipts() {
        try { view.displayReceipts(model.searchReceipts("", null, null, null, null, null)); }
        catch (SQLException e) { view.showMessage("Unable to load receipts: " + e.getMessage()); }
    }

    private void loadAllocations(String receiptNo) {
        try { view.displayAllocations(receiptNo == null ? List.of() : model.getAllocations(receiptNo)); }
        catch (SQLException e) { view.showMessage("Unable to load allocations: " + e.getMessage()); }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "FindSale" -> findSale();
            case "Add" -> addAllocation();
            case "Update" -> updateAllocation();
            case "Delete" -> deleteAllocation();
            case "Search" -> search();
            case "Refresh" -> { loadReceipts(); view.clearFields(); view.setUpdateEnabled(false); view.setAddEnabled(true); selectedReceiptNo=null; selectedAllocNo=0; loadAllocations(null); }
            case "Clear" -> { view.clearFields(); view.setUpdateEnabled(false); view.setAddEnabled(true); selectedReceiptNo=null; selectedAllocNo=0; }
            case "Back" -> view.dispose();
            default -> {}
        }
    }

    private void findSale() {
        try {
            String keyword = view.promptSaleKeyword();
            if (keyword == null) return;
            List<SaleOption> sales = model.searchEligibleSales(keyword, null);
            if (sales.isEmpty()) { view.showMessage("No eligible sales with remaining due found."); return; }
            SaleOption selected = view.chooseSale(sales);
            if (selected != null) view.setSaleInfo(selected);
        } catch (SQLException ex) { view.showMessage("Unable to search sales: " + ex.getMessage()); }
    }

    private void addAllocation() {
        try {
            Allocation a = view.getInput();
            model.addAllocation(a);
            view.showMessage("Allocation successfully recorded!");
            selectedReceiptNo = a.receiptNo; selectedAllocNo = 0;
            view.clearFields(); view.setUpdateEnabled(false); view.setAddEnabled(true);
            loadReceipts(); loadAllocations(a.receiptNo);
        } catch (DateTimeParseException ex) { view.showMessage("Invalid date. Use YYYY-MM-DD."); }
        catch (NumberFormatException ex) { view.showMessage("Invalid number format."); }
        catch (IllegalArgumentException | SQLException ex) { view.showMessage("Unable to add allocation: " + ex.getMessage()); }
    }

    private void updateAllocation() {
        if (selectedReceiptNo == null || selectedAllocNo <= 0) { view.showMessage("Select an allocation first."); return; }
        try {
            Allocation a = view.getInput();
            model.updateAllocation(selectedReceiptNo, selectedAllocNo, a);
            view.showMessage("Allocation successfully updated!");
            selectedReceiptNo = a.receiptNo; selectedAllocNo = a.allocationNo;
            loadReceipts(); loadAllocations(a.receiptNo);
            view.setUpdateEnabled(true); view.setAddEnabled(false);
        } catch (DateTimeParseException ex) { view.showMessage("Invalid date. Use YYYY-MM-DD."); }
        catch (NumberFormatException ex) { view.showMessage("Invalid number format."); }
        catch (IllegalArgumentException | SQLException ex) { view.showMessage("Unable to update allocation: " + ex.getMessage()); }
    }

    private void deleteAllocation() {
        if (selectedReceiptNo == null || selectedAllocNo <= 0) { view.showMessage("Select an allocation first."); return; }
        if (!view.confirmDelete()) return;
        try {
            model.deleteAllocation(selectedReceiptNo, selectedAllocNo);
            view.showMessage("Allocation deleted.");
            view.clearFields(); view.setUpdateEnabled(false); view.setAddEnabled(true);
            loadReceipts(); loadAllocations(selectedReceiptNo);
            selectedAllocNo = 0;
        } catch (SQLException ex) { view.showMessage("Unable to delete allocation: " + ex.getMessage()); }
    }

    private void search() {
        try {
            String kw = view.getSearchKeyword();
            List<ReceiptSummary> rows = model.searchReceipts(kw, null, null, null, null, null);
            view.displayReceipts(rows);
            if (rows.isEmpty()) { view.showMessage("No receipts matched."); loadAllocations(null); }
            else loadAllocations(rows.get(0).receiptNo);
        } catch (SQLException ex) { view.showMessage("Search failed: " + ex.getMessage()); }
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        String receiptNo = view.getSelectedReceiptNo();
        if (receiptNo == null) return;
        selectedReceiptNo = receiptNo;
        loadAllocations(receiptNo);
        view.setAddEnabled(true);
        view.setUpdateEnabled(false);
    }

    private void loadSelectedAllocation(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int allocNo = view.getSelectedAllocNo();
        String receiptNo = view.getSelectedAllocReceiptNo();
        if (receiptNo == null || allocNo <= 0) return;
        try {
            Allocation a = model.getAllocation(receiptNo, allocNo);
            if (a != null) {
                selectedReceiptNo = receiptNo; selectedAllocNo = allocNo;
                view.setAllocationFields(a);
                view.setUpdateEnabled(true); view.setAddEnabled(false);
            }
        } catch (SQLException ex) { view.showMessage("Unable to load allocation: " + ex.getMessage()); }
    }
}
