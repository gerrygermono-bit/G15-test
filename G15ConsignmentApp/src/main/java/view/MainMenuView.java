package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class MainMenuView extends JFrame {
    private final JButton storesButton = new JButton("Store Management");
    private final JButton productsButton = new JButton("Product Management");
    private final JButton placementsButton = new JButton("Placement Management");
    private final JButton movementsButton = new JButton("Sales and Returns");
    private final JButton remittancesButton = new JButton("Remittance Management");
    private final JButton reportsButton = new JButton("Reports");
    private final JLabel databaseStatus = new JLabel("Checking database connection...");

    public MainMenuView() {
        super("Consignment Inventory and Sales Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 560);
        setLocationRelativeTo(null);
        buildLayout();
    }

    private void buildLayout() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBorder(BorderFactory.createEmptyBorder(28, 36, 24, 36));
        root.setBackground(new Color(241, 246, 249));

        JLabel title = new JLabel("CONSIGNMENT INVENTORY & SALES MANAGEMENT", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        JLabel subtitle = new JLabel("Supplier Management System", SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        JPanel heading = new JPanel(new GridLayout(2, 1, 4, 4));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);

        JPanel buttons = new JPanel(new GridLayout(3, 2, 14, 14));
        buttons.setOpaque(false);
        JButton[] allButtons = {storesButton, productsButton, placementsButton,
                movementsButton, remittancesButton, reportsButton};
        for (JButton button : allButtons) {
            button.setFont(new Font("Arial", Font.BOLD, 16));
            button.setFocusPainted(false);
            button.setBackground(new Color(64, 116, 145));
            button.setForeground(Color.WHITE);
            buttons.add(button);
        }

        databaseStatus.setFont(new Font("Arial", Font.PLAIN, 12));
        databaseStatus.setForeground(new Color(70, 70, 70));

        root.add(heading, BorderLayout.NORTH);
        root.add(buttons, BorderLayout.CENTER);
        root.add(databaseStatus, BorderLayout.SOUTH);
        setContentPane(root);
    }

    public void addActionListener(ActionListener listener) {
        storesButton.setActionCommand("Stores");
        productsButton.setActionCommand("Products");
        placementsButton.setActionCommand("Placements");
        movementsButton.setActionCommand("Movements");
        remittancesButton.setActionCommand("Remittances");
        reportsButton.setActionCommand("Reports");
        storesButton.addActionListener(listener);
        productsButton.addActionListener(listener);
        placementsButton.addActionListener(listener);
        movementsButton.addActionListener(listener);
        remittancesButton.addActionListener(listener);
        reportsButton.addActionListener(listener);
    }

    public void setDatabaseStatus(String message) {
        databaseStatus.setText(message);
        databaseStatus.setForeground(message.startsWith("Connected")
                ? new Color(20, 120, 60) : new Color(170, 50, 40));
    }

    public void showComingSoon(String module) {
        JOptionPane.showMessageDialog(this,
                module + " will be implemented in the next portion.",
                "Module not implemented yet", JOptionPane.INFORMATION_MESSAGE);
    }
}
