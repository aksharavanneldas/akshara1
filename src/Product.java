import java.io.Serializable;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String name;
    private double price;
    private double costPrice;
    private int stockQuantity;

    public Product(String id, String name, double price, double costPrice, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.costPrice = costPrice;
        this.stockQuantity = stockQuantity;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public double getCostPrice() { return costPrice; }
    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    @Override
    public String toString() { return name; }
}
