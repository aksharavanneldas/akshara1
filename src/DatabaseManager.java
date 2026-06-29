import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String ORDERS_FILE = "orders_db.dat";
    private static final String PRODUCTS_FILE = "products_db.dat";

    @SuppressWarnings("unchecked")
    public static List<Order> loadOrders() {
        File file = new File(ORDERS_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<Order>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void saveOrder(Order order) {
        List<Order> orders = loadOrders();
        orders.add(order);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ORDERS_FILE))) {
            oos.writeObject(orders);
        } catch (IOException ignored) {}
    }

    @SuppressWarnings("unchecked")
    public static List<Product> loadProducts() {
        File file = new File(PRODUCTS_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<Product>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void saveProducts(List<Product> products) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(PRODUCTS_FILE))) {
            oos.writeObject(new ArrayList<>(products));
        } catch (IOException ignored) {}
    }
}
