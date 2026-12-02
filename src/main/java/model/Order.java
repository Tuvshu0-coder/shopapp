// Order = one row of the "orders" table (Lesson 15).
//
// Design point: productName, price, categoryId, deliveryName and deliveryFee are COPIED
// here when the order is placed. So if the product is later deleted or its price changes,
// the order history still shows what the customer actually paid.
//
// OOP point: getAmount() and getTotal() are CALCULATED properties. There is no "amount"
// field, but JSP can still write ${order.amount} because EL calls getAmount().
package model;

public class Order {
    private int id;
    private int productId;
    private String productName;  // product name at the time of ordering
    private int price;           // price at the time of ordering
    private int categoryId;      // category at the time of ordering
    private int userId;          // who ordered
    private int quantity;
    private String deliveryName; // "Standard" or "Express"
    private int deliveryFee;     // fee at the time of ordering
    private String orderedAt;    // filled by MySQL (DEFAULT CURRENT_TIMESTAMP)
    private String userName;     // NOT an orders column: comes from JOIN with users

    // When placing a new order: id = 0 and orderedAt = null (MySQL fills both).
    public Order(int id, int productId, String productName, int price, int categoryId,
                 int userId, int quantity, String deliveryName, int deliveryFee, String orderedAt) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.categoryId = categoryId;
        this.userId = userId;
        this.quantity = quantity;
        this.deliveryName = deliveryName;
        this.deliveryFee = deliveryFee;
        this.orderedAt = orderedAt;
    }

    // Amount = price x quantity (business rule F-07). JSP: ${order.amount}
    public int getAmount() {
        return price * quantity;
    }

    // Total = amount + delivery fee (business rule F-07). JSP: ${order.total}
    public int getTotal() {
        return getAmount() + deliveryFee;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getDeliveryName() { return deliveryName; }
    public void setDeliveryName(String deliveryName) { this.deliveryName = deliveryName; }

    public int getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(int deliveryFee) { this.deliveryFee = deliveryFee; }

    public String getOrderedAt() { return orderedAt; }
    public void setOrderedAt(String orderedAt) { this.orderedAt = orderedAt; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}
