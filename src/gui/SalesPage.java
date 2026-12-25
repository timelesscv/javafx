package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import service.*;
import model.*;

public class SalesPage extends JPanel {
    private InventoryManager inventory;
    private SalesManager sales;
    private Runnable refresh;
    private ArrayList<SaleItem> cart = new ArrayList<>();
    private DefaultTableModel cartModel;
    private JLabel totalLabel = new JLabel("Subtotal: 0.00 | Tax (15%): 0.00 | Total: 0.00 ETB");

    public SalesPage(InventoryManager inventory, SalesManager sales, Runnable refresh) {
        this.inventory = inventory;
        this.sales = sales;
        this.refresh = refresh;
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        JLabel title = new JLabel("New Sale");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        add(title, BorderLayout.NORTH);

        JPanel main = new JPanel(new GridLayout(1, 2, 15, 15));
        DefaultTableModel productModel = new DefaultTableModel(
            new String[]{"ID", "Product", "Price", "Stock"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable productTable = new JTable(productModel);
        for (Product p : inventory.getProducts()) productModel.addRow(new Object[]{
            p.getId(), p.getName(), p.getPrice(), p.getQuantity()});
        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createTitledBorder("Available Products"));
        left.add(new JScrollPane(productTable));
        main.add(left);

        cartModel = new DefaultTableModel(new String[]{"Product", "Qty", "Subtotal"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable cartTable = new JTable(cartModel);
        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(BorderFactory.createTitledBorder("Sale Cart"));
        right.add(new JScrollPane(cartTable));
        main.add(right);
        add(main, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField productId = new JTextField(5);
        JTextField quantity = new JTextField("1", 5);
        JButton add = new JButton("Add to Cart");
        JButton complete = new JButton("Complete Sale");
        controls.add(new JLabel("Product ID:")); controls.add(productId);
        controls.add(new JLabel("Quantity:")); controls.add(quantity);
        controls.add(add); controls.add(complete);
        bottom.add(controls, BorderLayout.NORTH);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 15));
        bottom.add(totalLabel, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        add.addActionListener(e -> {
            try {
                int id = Integer.parseInt(productId.getText());
                int qty = Integer.parseInt(quantity.getText());
                Product p = inventory.findProduct(id);
                if (p == null || qty <= 0 || qty > p.getQuantity()) {
                    JOptionPane.showMessageDialog(this, "Invalid product or quantity exceeds stock.");
                    return;
                }
                int alreadyInCart = 0;
                for (SaleItem item : cart) if (item.getProduct().getId() == id) alreadyInCart += item.getQuantity();
                if (alreadyInCart + qty > p.getQuantity()) {
                    JOptionPane.showMessageDialog(this, "Cart quantity exceeds available stock.");
                    return;
                }
                cart.add(new SaleItem(p, qty));
                refreshCart();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid product ID and quantity.");
            }
        });

        complete.addActionListener(e -> {
            Sale sale = sales.completeSale(cart);
            if (sale == null) {
                JOptionPane.showMessageDialog(this, "Cart is empty or stock is insufficient.");
                return;
            }
            JOptionPane.showMessageDialog(this, String.format(
                "Sale completed!%nSubtotal: %.2f%nTax (15%%): %.2f%nTotal: %.2f ETB",
                sale.getSubtotal(), sale.getTax(), sale.getTotal()));
            cart.clear(); refreshCart(); refresh.run();
            productModel.setRowCount(0);
            for (Product p : inventory.getProducts()) productModel.addRow(new Object[]{
                p.getId(), p.getName(), p.getPrice(), p.getQuantity()});
        });
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        double subtotal = 0;
        for (SaleItem item : cart) {
            cartModel.addRow(new Object[]{item.getProduct().getName(), item.getQuantity(),
                String.format("%.2f", item.getSubtotal())});
            subtotal += item.getSubtotal();
        }
        double tax = subtotal * 0.15;
        totalLabel.setText(String.format("Subtotal: %.2f | Tax (15%%): %.2f | Total: %.2f ETB",
            subtotal, tax, subtotal + tax));
    }
}
