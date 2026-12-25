package gui;

import javax.swing.*;
import java.awt.*;
import service.*;

public class SmartStockWindow extends JFrame {
    private JPanel content;
    private InventoryManager inventory;
    private SalesManager sales;
    private Dashboard dashboard;

    public SmartStockWindow(InventoryManager inventory, SalesManager sales) {
        this.inventory = inventory;
        this.sales = sales;
        setTitle("SmartStock | Inventory & Sales Management");
        setSize(1050, 680);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(28, 39, 56));
        sidebar.setPreferredSize(new Dimension(205, 0));
        sidebar.setLayout(new GridLayout(8, 1, 0, 8));
        JLabel logo = new JLabel("  SMARTSTOCK", SwingConstants.CENTER);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 20));
        sidebar.add(logo);
        addNav(sidebar, "Dashboard", () -> showDashboard());
        addNav(sidebar, "Products", () -> showPage(new ProductsPage(inventory, this::refreshDashboard)));
        addNav(sidebar, "Inventory", () -> showPage(new InventoryPage(inventory, this::refreshDashboard)));
        addNav(sidebar, "New Sale", () -> showPage(new SalesPage(inventory, sales, this::refreshDashboard)));
        JLabel footer = new JLabel("  Simple stock control", SwingConstants.CENTER);
        footer.setForeground(new Color(190, 200, 215));
        sidebar.add(footer);
        add(sidebar, BorderLayout.WEST);

        content = new JPanel(new BorderLayout());
        content.setBackground(new Color(245, 247, 250));
        add(content, BorderLayout.CENTER);
        showDashboard();
    }

    private void addNav(JPanel panel, String text, Runnable action) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(new Color(45, 61, 83));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.addActionListener(e -> action.run());
        panel.add(b);
    }

    private void showDashboard() {
        dashboard = new Dashboard(inventory, sales);
        showPage(dashboard);
    }

    private void refreshDashboard() {
        if (dashboard != null) dashboard.refresh();
    }

    private void showPage(JPanel page) {
        content.removeAll();
        content.add(page, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }
}
