import java.io.Serializable;

public class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private Product product;
    private int quantity;
    private double discount;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        this.discount = 0.0;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public double getSubtotal() {
        double basePrice = product.getPrice() * quantity;
        return basePrice - (basePrice * (discount / 100));
    }

    public double getProfit() {
        double revenue = getSubtotal();
        double cost = product.getCostPrice() * quantity;
        return revenue - cost;
    }
}
