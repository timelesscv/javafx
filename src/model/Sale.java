package model;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class Sale {
    private int id;
    private LocalDateTime date;
    private ArrayList<SaleItem> items;
    private double subtotal;
    private double tax;
    private double total;

    public Sale(int id, ArrayList<SaleItem> items) {
        this.id = id;
        this.date = LocalDateTime.now();
        this.items = new ArrayList<>(items);
        for (SaleItem item : items) subtotal += item.getSubtotal();
        tax = subtotal * 0.15;
        total = subtotal + tax;
    }

    public int getId() { return id; }
    public LocalDateTime getDate() { return date; }
    public ArrayList<SaleItem> getItems() { return new ArrayList<>(items); }
    public double getSubtotal() { return subtotal; }
    public double getTax() { return tax; }
    public double getTotal() { return total; }
}
