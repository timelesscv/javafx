package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import service.*;
import model.*;

public class Dashboard extends JPanel {
    private InventoryManager inventory;
    private SalesManager sales;
    private JLabel productsValue = new JLabel();
    private JLabel salesValue = new JLabel();
    private JLabel revenueValue = new JLabel();

    public Dashboard(InventoryManager inventory, SalesManager sales) {
        this.inventory = inventory;
        this.sales = sales;
        setLayout(new BorderLayout(18, 18));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setOpaque(false);
        JPanel cards = new JPanel(new GridLayout(1, 3, 15, 15));
        cards.setOpaque(false);
        cards.add(makeCard("Registered Products", productsValue));
        cards.add(makeCard("Completed Sales", salesValue));
        cards.add(makeCard("Total Revenue", revenueValue));
        center.add(cards, BorderLayout.NORTH);

        String[] cols = {"ID", "Product", "Category", "Price", "Quantity"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        for (Product p : inventory.getProducts()) {
            model.addRow(new Object[]{p.getId(), p.getName(), p.getCategory(),
                String.format("%.2f", p.getPrice()), p.getQuantity()});
        }
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("Current Products"));
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(tablePanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        refresh();
    }

    private JPanel makeCard(String title, JLabel value) {
        JPanel p = new JPanel(new GridLayout(2, 1, 5, 5));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 237)),
            BorderFactory.createEmptyBorder(15, 18, 15, 18)));
        JLabel t = new JLabel(title);
        t.setForeground(new Color(90, 100, 115));
        value.setFont(new Font("Arial", Font.BOLD, 25));
        p.add(t); p.add(value);
        return p;
    }

    public void refresh() {
        productsValue.setText(String.valueOf(inventory.getProducts().size()));
        salesValue.setText(String.valueOf(sales.getSales().size()));
        revenueValue.setText(String.format("%.2f ETB", sales.getTotalRevenue()));
    }
}
