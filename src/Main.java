import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Launch the Inventory Management System
        SwingUtilities.invokeLater(() -> {
            new InventorySystem().setVisible(true);
        });
    }
}
