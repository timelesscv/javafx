package service;

import model.*;
import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class SalesManager {
    private InventoryManager inventory;
    private ArrayList<Sale> sales = new ArrayList<>();
    private final String file = "data/sales.csv";

    public SalesManager(InventoryManager inventory) {
        this.inventory = inventory;
        loadSales();
    }

    public ArrayList<Sale> getSales() { return new ArrayList<>(sales); }

    public Sale completeSale(ArrayList<SaleItem> cart) {
        if (cart.isEmpty()) return null;
        for (SaleItem item : cart) {
            if (item.getQuantity() > item.getProduct().getQuantity()) return null;
        }
        for (SaleItem item : cart) {
            inventory.reduceStock(item.getProduct().getId(), item.getQuantity());
        }
        int id = sales.size() + 1;
        Sale sale = new Sale(id, cart);
        sales.add(sale);
        saveSale(sale);
        return sale;
    }

    public double getTotalRevenue() {
        double total = 0;
        for (Sale s : sales) total += s.getTotal();
        return total;
    }

    public void saveSale(Sale sale) {
        File f = new File(file);
        f.getParentFile().mkdirs();
        boolean header = !f.exists() || f.length() == 0;
        try (PrintWriter out = new PrintWriter(new FileWriter(f, true))) {
            if (header) out.println("saleId,date,subtotal,tax,total,items");
            StringBuilder items = new StringBuilder();
            for (SaleItem item : sale.getItems()) {
                if (items.length() > 0) items.append(" | ");
                items.append(item.getProduct().getName()).append(" x").append(item.getQuantity());
            }
            out.printf(Locale.US, "%d,%s,%.2f,%.2f,%.2f,%s%n",
                sale.getId(), sale.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                sale.getSubtotal(), sale.getTax(), sale.getTotal(), items.toString().replace(",", " "));
        } catch (IOException e) {
            System.out.println("Could not save sale: " + e.getMessage());
        }
    }

    private void loadSales() {
        File f = new File(file);
        if (!f.exists()) return;
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            String line;
            in.readLine();
            while ((line = in.readLine()) != null) {
                String[] a = line.split(",", 6);
                if (a.length >= 5) {
                    int id = Integer.parseInt(a[0]);
                    double subtotal = Double.parseDouble(a[2]);
                    // Past sales are retained in CSV. Dashboard revenue is rebuilt from this file.
                    sales.add(new Sale(id, new ArrayList<>()) {
                        @Override public double getSubtotal() { return subtotal; }
                        @Override public double getTax() { return Double.parseDouble(a[3]); }
                        @Override public double getTotal() { return Double.parseDouble(a[4]); }
                    });
                }
            }
        } catch (Exception e) {
            System.out.println("Could not load sales: " + e.getMessage());
        }
    }
}
