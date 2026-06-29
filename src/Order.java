import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    private String orderId;
    private String customerName;
    private String customerPhone;
    private List<CartItem> items;
    private double totalAmount;
    private LocalDateTime timestamp;

    public Order(String orderId, String customerName, String customerPhone, List<CartItem> items, double totalAmount) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.items = items;
        this.totalAmount = totalAmount;
        this.timestamp = LocalDateTime.now();
    }

    public String getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public List<CartItem> getItems() { return items; }
    public double getTotalAmount() { return totalAmount; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("[%s] Order #%s | %s | $%.2f", 
            timestamp.toLocalDate(), orderId, customerName, totalAmount);
    }
}
