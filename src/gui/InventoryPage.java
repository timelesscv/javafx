package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import service.*;
import model.*;

public class InventoryPage extends JPanel {
    private InventoryManager inventory;
    private Runnable refresh;
    private DefaultTableModel tableModel;

    public InventoryPage(InventoryManager inventory, Runnable refresh) {
        this.inventory = inventory;
        this.refresh = refresh;
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        JLabel title = new JLabel("Inventory Management");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        add(title, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Product", "Category", "Quantity"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField id = new JTextField(5);
        JTextField amount = new JTextField(6);
        JButton increase = new JButton("Add Stock");
        JButton decrease = new JButton("Remove Stock");
        controls.add(new JLabel("Product ID:")); controls.add(id);
        controls.add(new JLabel("Amount:")); controls.add(amount);
        controls.add(increase); controls.add(decrease);
        add(controls, BorderLayout.SOUTH);

        increase.addActionListener(e -> updateStock(id, amount, true));
        decrease.addActionListener(e -> updateStock(id, amount, false));
        refreshTable();
    }

    private void updateStock(JTextField idField, JTextField amountField, boolean add) {
        try {
            int id = Integer.parseInt(idField.getText());
            int amount = Integer.parseInt(amountField.getText());
            if (amount <= 0) throw new NumberFormatException();
            boolean success = inventory.changeQuantity(id, add ? amount : -amount);
            if (!success) JOptionPane.showMessageDialog(this, "Product not found or insufficient stock.");
            else { refreshTable(); refresh.run(); }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid product ID and positive amount.");
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Product p : inventory.getProducts()) tableModel.addRow(new Object[]{
            p.getId(), p.getName(), p.getCategory(), p.getQuantity()});
    }
}
