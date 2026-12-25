package service;

import model.*;
import javax.swing.JOptionPane;
import java.io.*;
import java.util.*;

public class InventoryManager {
    private ArrayList<Product> products = new ArrayList<>();
    private final String file = "data/products.csv";

    public InventoryManager() {
        loadProducts();
        if (products.isEmpty()) {
            addDefaultProducts();
            saveProducts();
        }
    }

    private void addDefaultProducts() {
        int id = 1000;
        String[][] names = {
            {"Chair", "Table", "Bookshelf", "Desk", "Cabinet"},
            {"T-Shirt", "Jeans", "Jacket", "Hoodie", "Uniform"},
            {"Headphones", "Keyboard", "Mouse", "Monitor", "USB Drive"},
            {"Bottled Water", "Rice", "Cooking Oil", "Coffee", "Biscuits"},
            {"Detergent", "Disinfectant", "Dish Soap", "Bleach", "Floor Cleaner"}
        };
        String[] categories = {"Furniture", "Clothing", "Electronics", "Food & Beverages", "Cleaning & Sanitation"};
        for (int c = 0; c < names.length; c++) {
            for (String name : names[c]) {
                products.add(createProduct(id++, name, categories[c], 100.0, 10));
            }
        }
    }

    private Product createProduct(int id, String name, String category, double price, int quantity) {
        switch (category) {
            case "Furniture": return new Furniture(id, name, 1000, 30);
            case "Clothing": return new Clothing(id, name, 500, 40);
            case "Electronics": return new Electronics(id, name, 2450, 18);
            case "Food & Beverages": return new FoodBeverage(id, name, 200, 70);
            case "Cleaning & Sanitation": return new CleaningProduct(id, name,156, 66);
            default: return new Product(id, name, category, price, quantity);
        }
    }

    public ArrayList<Product> getProducts() { return new ArrayList<>(products); }

    public Product findProduct(int id) {
        for (Product p : products) if (p.getId() == id) return p;
        return null;
    }

    public void addProduct(String name, String category, double price, int quantity) {
        int nextId = 1000;
        for (Product p : products) nextId = Math.max(nextId, p.getId() + 1);
        products.add(createProduct(nextId, name, category, price, quantity));
        saveProducts();
    }

    public boolean changeQuantity(int id, int amount) {
        Product p = findProduct(id);
        if (p == null || p.getQuantity() + amount < 0) return false;
        p.setQuantity(p.getQuantity() + amount);
        saveProducts();
        return true;
    }

    public boolean reduceStock(int id, int amount) {
        Product p = findProduct(id);
        if (p == null || !p.decreaseQuantity(amount)) return false;
        saveProducts();
        return true;
    }

    public void saveProducts() {
        File f = new File(file);
        f.getParentFile().mkdirs();
        try (PrintWriter out = new PrintWriter(new FileWriter(f))) {
            out.println("id,name,category,price,quantity");
            for (Product p : products) {
                out.printf(Locale.US, "%d,%s,%s,%.2f,%d%n",
                    p.getId(), clean(p.getName()), clean(p.getCategory()), p.getPrice(), p.getQuantity());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Could not save products: " + e.getMessage());
        }
    }

    private void loadProducts() {
        File f = new File(file);
        if (!f.exists()) return;
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            String line;
            in.readLine();
            while ((line = in.readLine()) != null) {
                String[] a = line.split(",", -1);
                if (a.length == 5) {
                    products.add(createProduct(Integer.parseInt(a[0]), a[1], a[2],
                        Double.parseDouble(a[3]), Integer.parseInt(a[4])));
                }
            }
        } catch (Exception e) {
            products.clear();
            System.out.println("Could not load products: " + e.getMessage());
        }
    }

    private String clean(String value) { return value.replace(",", " "); }
}
