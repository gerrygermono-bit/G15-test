
package controller;

import model.*;
import view.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainMenuController implements ActionListener {

    private final MainMenuView view;
    private final MainMenuModel model;

    public MainMenuController(MainMenuView view, MainMenuModel model) {

        this.view = view;
        this.model = model;

        this.view.addActionListener(this);
        this.view.setDatabaseStatus(model.checkDatabaseConnection());
    }

    @Override
    public void actionPerformed(ActionEvent event) {

        String command = event.getActionCommand();

        switch (command) {

            case "Stores" -> {
                StoreView v = new StoreView();
                new StoreController(v, new StoreModel());
                v.setVisible(true);
            }

            case "Products" -> {
                ProductView v = new ProductView();
                new ProductController(v, new ProductModel());
                v.setVisible(true);
            }

            case "Placements" -> new PlacementController();

            case "Movements" -> new MovementController();

            case "Remittances" -> {
                RemittanceView v = new RemittanceView();
                new RemittanceController(v, new RemittanceModel());
                v.setVisible(true);
            }

            case "Reports" -> showReportsMenu();

            default -> {
            }
        }
    }

    private void showReportsMenu() {

        String[] reports = {
                "Report 1 - Store Placement Participation",
                "Report 2 - Product Placement Coverage",
                "Report 3 - Recorded Gross Sales by Store and Product",
                "Report 4 - Recorded Supplier Receipts by Store and Method",
                "Cancel"
        };

        JDialog dialog = new JDialog(view, "Reports Menu", true);
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        panel.add(new JLabel("Select a report to open:"));

        final int[] choice = {-1};
        for (int i = 0; i < reports.length; i++) {
            final int idx = i;
            JButton button = new JButton(reports[i]);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.addActionListener(e -> {
                choice[0] = idx;
                dialog.dispose();
            });
            panel.add(button);
        }

        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(view);
        dialog.setVisible(true);

        switch (choice[0]) {

            case 0 -> {
                Report1View v = new Report1View();
                new Report1Controller(v, new Report1Model());
                v.setVisible(true);
            }

            case 1 -> {
                ProductPlacementCoverageView v =
                        new ProductPlacementCoverageView();

                new ProductPlacementCoverageController(
                        v, new ProductPlacementCoverageModel()
                );

                v.setVisible(true);
            }

            case 2 -> {
                Report3View v = new Report3View();
                new Report3Controller(v, new Report3Model());
                v.setVisible(true);
            }

            case 3 -> {
                Report4View v = new Report4View();
                new Report4Controller(v, new Report4Model());
                v.setVisible(true);
            }

            default -> {
            }
        }
    }
}
