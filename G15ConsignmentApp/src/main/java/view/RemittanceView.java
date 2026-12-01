
package view;

import model.RemittanceModel;
import model.RemittanceModel.Allocation;
import model.RemittanceModel.ReceiptSummary;
import model.RemittanceModel.SaleOption;

import javax.swing.*;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class RemittanceView extends JFrame {

    private final JTextField receiptNoField = new JTextField(12);
    private final JTextField allocationNoField = new JTextField(8);
    private final JTextField receivedDateField = new JTextField(10);
    private final JComboBox<String> payModeField = new JComboBox<>(new String[]{"Cash", "BankTransfer", "Check"});
    private final JTextField payRefField = new JTextField(12);
    private final JTextArea remarksArea = new JTextArea(2, 20);
    private final JTextField searchField = new JTextField(18);

    private final JTextField moveNoField = new JTextField(12);
    private final JTextField saleInfoField = new JTextField(30);
    private final JTextField allocationAmountField = new JTextField(10);

    private final JButton findSaleButton = new JButton("Find Sale");
    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton searchButton = new JButton("Search");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton clearButton = new JButton("Clear");
    private final JButton backButton = new JButton("Back");

    private final DefaultTableModel receiptTableModel =
            new DefaultTableModel(
                    new String[]{"Receipt No", "Received Date", "Store",
                            "Payment Mode", "Payment Reference",
                            "Allocation Count", "Total Amount"},
                    0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final DefaultTableModel allocationTableModel =
            new DefaultTableModel(
                    new String[]{"Receipt No", "Allocation No", "Movement No",
                            "Received Date", "Amount", "Payment Mode", "Payment Reference"},
                    0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable receiptTable = new JTable(receiptTableModel);
    private final JTable allocationTable = new JTable(allocationTableModel);

    public RemittanceView() {
        setTitle("Remittance Management");
        setSize(1150, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("REMITTANCE MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Receipt and Allocation Details"));

        form.add(new JLabel("Receipt No:"));
        form.add(receiptNoField);

        form.add(new JLabel("Allocation No:"));
        form.add(allocationNoField);

        form.add(new JLabel("Received Date (YYYY-MM-DD):"));
        form.add(receivedDateField);

        form.add(new JLabel("Payment Mode:"));
        form.add(payModeField);

        form.add(new JLabel("Payment Reference:"));
        form.add(payRefField);

        form.add(new JLabel("Movement No:"));
        form.add(moveNoField);

        form.add(new JLabel("Selected Sale:"));
        form.add(saleInfoField);

        form.add(new JLabel("Allocation Amount:"));
        form.add(allocationAmountField);

        form.add(new JLabel("Remarks:"));
        form.add(new JScrollPane(remarksArea));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(findSaleButton);
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        buttons.add(backButton);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Search receipts:"));
        search.add(searchField);
        search.add(searchButton);
        search.add(refreshButton);

        JPanel upper = new JPanel(new BorderLayout(5, 5));
        upper.add(form, BorderLayout.CENTER);
        upper.add(buttons, BorderLayout.SOUTH);

        JPanel receipts = new JPanel(new BorderLayout());
        receipts.setBorder(BorderFactory.createTitledBorder("Receipts"));
        receipts.add(new JScrollPane(receiptTable), BorderLayout.CENTER);

        JPanel allocations = new JPanel(new BorderLayout());
        allocations.setBorder(BorderFactory.createTitledBorder("Receipt Allocations"));
        allocations.add(new JScrollPane(allocationTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                receipts,
                allocations
        );
        split.setResizeWeight(0.5);

        JPanel center = new JPanel(new BorderLayout(5, 5));
        center.add(search, BorderLayout.NORTH);
        center.add(split, BorderLayout.CENTER);

        JSplitPane content = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                upper,
                center
        );

        content.setResizeWeight(0.35);

        main.add(content, BorderLayout.CENTER);

        add(main);

        saleInfoField.setEditable(false);
        moveNoField.setEditable(false);
        updateButton.setEnabled(false);
    }

    public void addActionListeners(ActionListener listener) {
        findSaleButton.setActionCommand("FindSale");
        addButton.setActionCommand("Add");
        updateButton.setActionCommand("Update");
        deleteButton.setActionCommand("Delete");
        searchButton.setActionCommand("Search");
        refreshButton.setActionCommand("Refresh");
        clearButton.setActionCommand("Clear");
        backButton.setActionCommand("Back");

        findSaleButton.addActionListener(listener);
        addButton.addActionListener(listener);
        updateButton.addActionListener(listener);
        deleteButton.addActionListener(listener);
        searchButton.addActionListener(listener);
        refreshButton.addActionListener(listener);
        clearButton.addActionListener(listener);
        backButton.addActionListener(listener);
    }

    public void addReceiptSelectionListener(ListSelectionListener listener) {
        receiptTable.getSelectionModel().addListSelectionListener(listener);
    }

    public void addAllocationSelectionListener(ListSelectionListener listener) {
        allocationTable.getSelectionModel().addListSelectionListener(listener);
    }

    public void displayReceipts(List<ReceiptSummary> rows) {
        receiptTableModel.setRowCount(0);

        for (ReceiptSummary r : rows) {
            receiptTableModel.addRow(new Object[]{
                    r.receiptNo,
                    r.receiveDate,
                    r.storeName,
                    r.paymentMode,
                    r.paymentRef,
                    r.allocationCount,
                    r.totalAmount
            });
        }
    }

    public void displayAllocations(List<Allocation> rows) {
        allocationTableModel.setRowCount(0);

        for (Allocation a : rows) {
            allocationTableModel.addRow(new Object[]{
                    a.receiptNo,
                    a.allocationNo,
                    a.moveNo,
                    a.receiveDate,
                    a.amount,
                    a.paymentMode,
                    a.paymentRef
            });
        }
    }

    public String getSelectedReceiptNo() {
        int row = receiptTable.getSelectedRow();
        if (row == -1) return null;
        return receiptTableModel.getValueAt(row, 0).toString();
    }

    public int getSelectedAllocNo() {
        int row = allocationTable.getSelectedRow();
        if (row == -1) return 0;
        return Integer.parseInt(
                allocationTableModel.getValueAt(row, 1).toString()
        );
    }

    public String getSelectedAllocReceiptNo() {
        int row = allocationTable.getSelectedRow();
        if (row == -1) return null;
        return allocationTableModel.getValueAt(row, 0).toString();
    }

    public void setUpdateEnabled(boolean enabled) {
        updateButton.setEnabled(enabled);
    }

    public void setAddEnabled(boolean enabled) {
        addButton.setEnabled(enabled);
    }

    public String getSearchKeyword() {
        return searchField.getText().trim();
    }

    public void clearFields() {
        receiptNoField.setText("");
        receivedDateField.setText("");
        payModeField.setSelectedIndex(0);
        payRefField.setText("");
        moveNoField.setText("");
        saleInfoField.setText("");
        allocationAmountField.setText("");
        remarksArea.setText("");
        receiptTable.clearSelection();
        allocationTable.clearSelection();
        allocationNoField.setText("");
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public boolean confirmDelete() {
        return JOptionPane.showConfirmDialog(
                this,
                "Delete this allocation?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION;
    }

    public String promptSaleKeyword() {
        return JOptionPane.showInputDialog(
                this,
                "Enter a movement reference or sale reference:"
        );
    }

    public SaleOption chooseSale(List<SaleOption> sales) {
        return (SaleOption) JOptionPane.showInputDialog(
                this,
                "Choose a sale:",
                "Eligible Sales",
                JOptionPane.PLAIN_MESSAGE,
                null,
                sales.toArray(),
                sales.get(0)
        );
    }

    public void setSaleInfo(SaleOption sale) {
        moveNoField.setText(sale.moveNo);

        saleInfoField.setText(
                sale.storeName + " | "
                        + sale.productName + " | "
                        + sale.quantity + " units | "
                        + sale.remainingDue
        );
    }


    public Allocation getInput() {
        Allocation allocation = new Allocation();
        allocation.receiptNo = receiptNoField.getText().trim();
        String allocationNo = allocationNoField.getText().trim();
        allocation.allocationNo = allocationNo.isEmpty() ? 0 : Integer.parseInt(allocationNo);
        allocation.moveNo = moveNoField.getText().trim();
        allocation.receiveDate = java.time.LocalDate.parse(receivedDateField.getText().trim());
        allocation.amount = new java.math.BigDecimal(allocationAmountField.getText().trim());
        Object selectedMode = payModeField.getSelectedItem();
        allocation.paymentMode = selectedMode == null ? "" : selectedMode.toString().trim();
        allocation.paymentRef = payRefField.getText().trim();
        allocation.remarks = remarksArea.getText().trim();
        return allocation;
    }


    public void setAllocationFields(Allocation allocation) {
        receiptNoField.setText(allocation.receiptNo);
        allocationNoField.setText(String.valueOf(allocation.allocationNo));
        moveNoField.setText(allocation.moveNo);

        receivedDateField.setText(
                allocation.receiveDate == null
                        ? ""
                        : allocation.receiveDate.toString()
        );

        allocationAmountField.setText(
                allocation.amount == null
                        ? ""
                        : allocation.amount.toString()
        );

        if (allocation.paymentMode == null || allocation.paymentMode.isBlank()) {
            payModeField.setSelectedIndex(0);
        } else {
            payModeField.setSelectedItem(allocation.paymentMode);
        }
        payRefField.setText(allocation.paymentRef);
        remarksArea.setText(allocation.remarks);
    }
}
