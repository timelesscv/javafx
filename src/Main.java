import javax.swing.*;
import java.awt.*;
import model.*;
import service.*;
import gui.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InventoryManager inventory = new InventoryManager();
            SalesManager sales = new SalesManager(inventory);
            SmartStockWindow window = new SmartStockWindow(inventory, sales);
            window.setVisible(true);
        });
    }
}
