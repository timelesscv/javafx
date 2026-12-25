package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import service.*;
import model.*;

public class ProductsPage extends JPanel {
    private InventoryManager inventory;
    private Runnable refresh;
    private DefaultTableModel tableModel;

    public ProductsPage(InventoryManager inventory, Runnable refresh) {
        this.inventory = inventory;
        this.refresh = refresh;
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        JLabel title = new JLabel("Products");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        add(title, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Category", "Unit Price (ETB)", "Quantity"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JTextField name = new JTextField(12);
        JComboBox<String> category = new JComboBox<>(new String[]{
            "Furniture", "Clothing", "Electronics", "Food & Beverages", "Cleaning & Sanitation"});
        JTextField price = new JTextField("100", 7);
        JTextField quantity = new JTextField("10", 5);
        JButton add = new JButton("Add Product");
        form.add(new JLabel("Name:")); form.add(name);
        form.add(new JLabel("Category:")); form.add(category);
        form.add(new JLabel("Price:")); form.add(price);
        form.add(new JLabel("Qty:")); form.add(quantity);
        form.add(add);
        add(form, BorderLayout.SOUTH);

        add.addActionListener(e -> {
            try {
                if (name.getText().trim().isEmpty()) throw new IllegalArgumentException("Enter a product name.");
                double p = Double.parseDouble(price.getText());
                int q = Integer.parseInt(quantity.getText());
                if (p < 0 || q < 0) throw new IllegalArgumentException("Price and quantity cannot be negative.");
                inventory.addProduct(name.getText().trim(), (String) category.getSelectedItem(), p, q);
                name.setText(""); refreshTable(); refresh.run();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Price and quantity must be valid numbers.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Product p : inventory.getProducts()) tableModel.addRow(new Object[]{
            p.getId(), p.getName(), p.getCategory(), p.getPrice(), p.getQuantity()});
    }
}
