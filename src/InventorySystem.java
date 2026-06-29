import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class InventorySystem extends JFrame {
    private static final String APP_NAME = "Quick Supermart Inventory";

    private List<Product> products = new ArrayList<>();
    private List<CartItem> cart = new ArrayList<>();
    
    // Stats
    private double totalRevenue = 0;
    private double totalProfit = 0;
    private int itemsSold = 0;

    private JTable productTable, cartTable;
    private DefaultTableModel productModel, cartModel;
    private JTextField searchField, offerField, custNameField, custPhoneField;
    private JLabel revenueLabel, profitLabel, soldLabel;
    private JComboBox<String> stockFilter;

    // Colors
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(44, 62, 80);
    private final Color ACCENT_COLOR = new Color(39, 174, 96);
    private final Color BG_COLOR = new Color(236, 240, 241);
    private final Color ALERT_COLOR = new Color(255, 204, 204); // Light Red for low stock

    public InventorySystem() {
        initData();
        setupUI();
        calculateInitialStats();
    }

    private void calculateInitialStats() {
        List<Order> history = DatabaseManager.loadOrders();
        totalRevenue = 0; totalProfit = 0; itemsSold = 0;
        for (Order o : history) {
            totalRevenue += o.getTotalAmount();
            for (CartItem item : o.getItems()) {
                itemsSold += item.getQuantity();
                totalProfit += item.getProfit();
            }
        }
        updateStats();
    }

    private void setupUI() {
        setTitle(APP_NAME);
        setSize(1400, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG_COLOR);

        // --- TOP PANEL ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setPreferredSize(new Dimension(1400, 70));
        JLabel title = new JLabel("  " + APP_NAME.toUpperCase(), JLabel.LEFT);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        headerPanel.add(title, BorderLayout.WEST);
        
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        headerRight.setOpaque(false);
        stockFilter = new JComboBox<>(new String[]{"All Stock", "In Stock", "Out of Stock"});
        stockFilter.addActionListener(e -> filterStock());
        headerRight.add(new JLabel("View Mode: "));
        headerRight.getComponent(headerRight.getComponentCount()-1).setForeground(Color.WHITE);
        headerRight.add(stockFilter);
        headerPanel.add(headerRight, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // --- CENTER PANEL (Inventory) ---
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 5));
        centerPanel.setOpaque(false);

        JPanel invControls = new JPanel(new BorderLayout());
        invControls.setOpaque(false);
        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBox.setOpaque(false);
        searchField = new JTextField(20);
        JButton searchBtn = createStyledButton("Search Product", ACCENT_COLOR);
        searchBox.add(new JLabel("Product Search: "));
        searchBox.add(searchField); searchBox.add(searchBtn);
        JButton addProdBtn = createStyledButton("+ Add New Item", PRIMARY_COLOR);
        invControls.add(searchBox, BorderLayout.WEST);
        invControls.add(addProdBtn, BorderLayout.EAST);
        centerPanel.add(invControls, BorderLayout.NORTH);

        productModel = new DefaultTableModel(new String[]{"ID", "Name", "Price", "Cost", "Stock"}, 0);
        productTable = new JTable(productModel);
        styleInventoryTable();
        centerPanel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        JPanel invActions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        invActions.setOpaque(false);
        JButton addToCartBtn = createStyledButton("ADD SELECTED TO CART >>", ACCENT_COLOR);
        addToCartBtn.setPreferredSize(new Dimension(300, 40));
        JButton updateStockBtn = createStyledButton("Modify Stock Level", SECONDARY_COLOR);
        invActions.add(addToCartBtn); invActions.add(updateStockBtn);
        centerPanel.add(invActions, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);

        // --- EAST PANEL (Cart & Customer Info) ---
        JPanel eastPanel = new JPanel(new BorderLayout());
        eastPanel.setPreferredSize(new Dimension(480, 0));
        eastPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));
        eastPanel.setOpaque(false);

        JPanel cartContainer = new JPanel(new BorderLayout());
        cartContainer.setBorder(BorderFactory.createTitledBorder("Checkout Terminal"));
        JPanel custInfoPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        custInfoPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));
        custNameField = new JTextField(); custPhoneField = new JTextField();
        custInfoPanel.add(new JLabel("Customer Name:")); custInfoPanel.add(custNameField);
        custInfoPanel.add(new JLabel("Mobile Number:")); custInfoPanel.add(custPhoneField);
        cartContainer.add(custInfoPanel, BorderLayout.NORTH);

        cartModel = new DefaultTableModel(new String[]{"Item", "Qty", "Subtotal"}, 0);
        cartTable = new JTable(cartModel);
        styleTable(cartTable);
        cartContainer.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel cartOps = new JPanel(new GridLayout(3, 1, 5, 5));
        JPanel qtyPanel = new JPanel(new FlowLayout());
        JButton qPlus = createStyledButton("+", ACCENT_COLOR);
        JButton qMinus = createStyledButton("-", new Color(192, 57, 43));
        offerField = new JTextField("0", 4);
        JButton applyOffer = createStyledButton("Apply Offer", PRIMARY_COLOR);
        qtyPanel.add(new JLabel("Qty:")); qtyPanel.add(qPlus); qtyPanel.add(qMinus);
        qtyPanel.add(new JLabel(" Offer %:")); qtyPanel.add(offerField); qtyPanel.add(applyOffer);
        JButton checkoutBtn = createStyledButton("PLACE ORDER", ACCENT_COLOR);
        checkoutBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        cartOps.add(qtyPanel); cartOps.add(checkoutBtn);
        cartContainer.add(cartOps, BorderLayout.SOUTH);
        eastPanel.add(cartContainer, BorderLayout.CENTER);
        add(eastPanel, BorderLayout.EAST);

        // --- SOUTH PANEL (Dashboard) ---
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(SECONDARY_COLOR);
        southPanel.setPreferredSize(new Dimension(1400, 100));
        southPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);
        revenueLabel = createStatLabel("REVENUE: $0.00");
        profitLabel = createStatLabel("TOTAL PROFIT: $0.00");
        soldLabel = createStatLabel("ITEMS SOLD: 0");
        statsPanel.add(revenueLabel); statsPanel.add(profitLabel); statsPanel.add(soldLabel);
        JPanel auditPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        auditPanel.setOpaque(false);
        JButton viewHistoryBtn = createStyledButton("Full Audit History", PRIMARY_COLOR);
        auditPanel.add(viewHistoryBtn);
        southPanel.add(statsPanel, BorderLayout.CENTER);
        southPanel.add(auditPanel, BorderLayout.EAST);
        add(southPanel, BorderLayout.SOUTH);

        // --- LISTENERS ---
        searchBtn.addActionListener(e -> searchProducts());
        addProdBtn.addActionListener(e -> addNewProduct());
        addToCartBtn.addActionListener(e -> addToCart());
        qPlus.addActionListener(e -> updateQty(1));
        qMinus.addActionListener(e -> updateQty(-1));
        applyOffer.addActionListener(e -> applyOffer());
        checkoutBtn.addActionListener(e -> checkout());
        updateStockBtn.addActionListener(e -> updateStockLevel());
        viewHistoryBtn.addActionListener(e -> searchPastOrders());

        updateProductTable(products);
        setLocationRelativeTo(null);
    }

    private void initData() {
        products = DatabaseManager.loadProducts();
        if (products.isEmpty()) {
            products.add(new Product("P001", "MacBook Pro", 2000.00, 1500.00, 15));
            products.add(new Product("P002", "Magic Mouse", 80.00, 40.00, 5));
            products.add(new Product("P003", "Mechanical Keyboard", 150.00, 90.00, 8));
            DatabaseManager.saveProducts(products);
        }
    }

    private void styleInventoryTable() {
        styleTable(productTable);
        productTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                int stock = (int) table.getValueAt(row, 4);
                if (!isSelected) {
                    if (stock <= 10) c.setBackground(ALERT_COLOR);
                    else c.setBackground(Color.WHITE);
                }
                setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        });
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.getTableHeader().setBackground(SECONDARY_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for(int i=0; i<table.getColumnCount(); i++) table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg); btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        return btn;
    }

    private JLabel createStatLabel(String text) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        return label;
    }

    private void updateProductTable(List<Product> list) {
        productModel.setRowCount(0);
        for (Product p : list) {
            productModel.addRow(new Object[]{p.getId(), p.getName(), "$"+p.getPrice(), "$"+p.getCostPrice(), p.getStockQuantity()});
        }
    }

    private void filterStock() {
        String s = (String) stockFilter.getSelectedItem();
        if ("In Stock".equals(s)) updateProductTable(products.stream().filter(p -> p.getStockQuantity() > 0).collect(Collectors.toList()));
        else if ("Out of Stock".equals(s)) updateProductTable(products.stream().filter(p -> p.getStockQuantity() <= 0).collect(Collectors.toList()));
        else updateProductTable(products);
    }

    private void searchProducts() {
        String q = searchField.getText().toLowerCase();
        updateProductTable(products.stream().filter(p -> p.getName().toLowerCase().contains(q) || p.getId().toLowerCase().contains(q)).collect(Collectors.toList()));
    }

    private void addNewProduct() {
        JTextField idF = new JTextField(); JTextField nameF = new JTextField();
        JTextField priceF = new JTextField(); JTextField costF = new JTextField(); JTextField stockF = new JTextField();
        Object[] msg = { "ID:", idF, "Name:", nameF, "Selling Price:", priceF, "Cost Price:", costF, "Stock:", stockF };
        if (JOptionPane.showConfirmDialog(this, msg, "New Product", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (products.stream().anyMatch(p -> p.getId().equalsIgnoreCase(idF.getText()))) {
                JOptionPane.showMessageDialog(this, "ID exists!"); return;
            }
            try {
                products.add(new Product(idF.getText(), nameF.getText(), Double.parseDouble(priceF.getText()), Double.parseDouble(costF.getText()), Integer.parseInt(stockF.getText())));
                DatabaseManager.saveProducts(products);
                updateProductTable(products);
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error in input."); }
        }
    }

    private void addToCart() {
        int row = productTable.getSelectedRow();
        if (row < 0) return;
        Product p = products.stream().filter(x -> x.getId().equals(productModel.getValueAt(row, 0))).findFirst().get();
        if (p.getStockQuantity() <= 0) { JOptionPane.showMessageDialog(this, "Out of Stock!"); return; }
        CartItem existing = cart.stream().filter(c -> c.getProduct().getId().equals(p.getId())).findFirst().orElse(null);
        if (existing != null) {
            if (existing.getQuantity() < p.getStockQuantity()) existing.setQuantity(existing.getQuantity() + 1);
        } else { cart.add(new CartItem(p, 1)); }
        updateCartModel();
    }

    private void updateQty(int d) {
        int r = cartTable.getSelectedRow();
        if (r < 0) return;
        CartItem item = cart.get(r);
        int n = item.getQuantity() + d;
        if (n <= 0) cart.remove(r);
        else if (n <= item.getProduct().getStockQuantity()) item.setQuantity(n);
        updateCartModel();
    }

    private void updateCartModel() {
        cartModel.setRowCount(0);
        for(CartItem i : cart) cartModel.addRow(new Object[]{i.getProduct().getName(), i.getQuantity(), String.format("$%.2f", i.getSubtotal())});
    }

    private void applyOffer() {
        int r = cartTable.getSelectedRow();
        if (r >= 0) { try { cart.get(r).setDiscount(Double.parseDouble(offerField.getText())); updateCartModel(); } catch(Exception ignored){} }
    }

    private void checkout() {
        if (cart.isEmpty()) return;
        String name = custNameField.getText().trim();
        String phone = custPhoneField.getText().trim();
        if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Customer name required!"); return; }

        double total = 0;
        StringBuilder sb = new StringBuilder();
        sb.append("===============================\n");
        sb.append("    ").append(APP_NAME.toUpperCase()).append("\n");
        sb.append("===============================\n");
        sb.append("Customer: ").append(name).append("\nPhone   : ").append(phone).append("\n");
        sb.append("Date    : ").append(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n");
        sb.append("-------------------------------\n");
        sb.append(String.format("%-15s %-3s %s\n", "Item", "Qty", "Price"));
        for (CartItem item : cart) {
            sb.append(String.format("%-15s %-3d $%.2f\n", item.getProduct().getName(), item.getQuantity(), item.getSubtotal()));
            total += item.getSubtotal();
        }
        sb.append("-------------------------------\n");
        sb.append(String.format("TOTAL AMOUNT:         $%.2f\n", total));
        sb.append("===============================\n");
        sb.append("   THANK YOU FOR YOUR VISIT!   \n");

        // Receipt Window with Print Option
        JTextArea receiptArea = new JTextArea(sb.toString());
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setEditable(false);
        
        JPanel previewPanel = new JPanel(new BorderLayout());
        previewPanel.add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        JButton printBtn = new JButton("Print Official Receipt");
        printBtn.addActionListener(e -> {
            try { receiptArea.print(); } catch (PrinterException ex) { JOptionPane.showMessageDialog(this, "Printer Error: " + ex.getMessage()); }
        });
        previewPanel.add(printBtn, BorderLayout.SOUTH);

        int res = JOptionPane.showConfirmDialog(this, previewPanel, "Receipt Preview", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (res == JOptionPane.OK_OPTION) {
            for (CartItem item : cart) item.getProduct().setStockQuantity(item.getProduct().getStockQuantity() - item.getQuantity());
            DatabaseManager.saveOrder(new Order(UUID.randomUUID().toString().substring(0, 8), name, phone, new ArrayList<>(cart), total));
            DatabaseManager.saveProducts(products); // Store updated stock
            cart.clear(); custNameField.setText(""); custPhoneField.setText("");
            updateCartModel(); updateProductTable(products); calculateInitialStats();
        }
    }

    private void searchPastOrders() {
        String s = JOptionPane.showInputDialog(this, "Search Records:");
        if (s == null) return;
        List<Order> orders = DatabaseManager.loadOrders().stream().filter(o -> o.getCustomerName().toLowerCase().contains(s.toLowerCase()) || o.getCustomerPhone().contains(s)).collect(Collectors.toList());
        if (orders.isEmpty()) JOptionPane.showMessageDialog(this, "No records.");
        else JOptionPane.showMessageDialog(this, new JScrollPane(new JList<>(orders.toArray(new Order[0]))), "Audit History", JOptionPane.PLAIN_MESSAGE);
    }

    private void updateStats() {
        revenueLabel.setText(String.format("REVENUE: $%.2f", totalRevenue));
        profitLabel.setText(String.format("TOTAL PROFIT: $%.2f", totalProfit));
        soldLabel.setText("ITEMS SOLD: " + itemsSold);
    }

    private void updateStockLevel() {
        int r = productTable.getSelectedRow();
        if (r < 0) return;
        Product p = products.stream().filter(x -> x.getId().equals(productModel.getValueAt(r, 0))).findFirst().get();
        String v = JOptionPane.showInputDialog("New stock for " + p.getName(), p.getStockQuantity());
        if (v != null) { try { p.setStockQuantity(Integer.parseInt(v)); DatabaseManager.saveProducts(products); updateProductTable(products); } catch (Exception ignored) {} }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InventorySystem().setVisible(true));
    }
}
