// Sales = one row of the Sales Report (Lesson 16).
// Not a database table: it holds the result of a GROUP BY query
// (e.g. "Wireless Mouse, 3 sold, 135000").
// The same class is used for "By Product" and "By Category" (name = product or category name).
package model;

public class Sales {
    private String name;   // product name OR category name
    private int quantity;  // SUM(quantity)
    private int amount;    // SUM(price * quantity), delivery fee NOT included

    public Sales(String name, int quantity, int amount) {
        this.name = name;
        this.quantity = quantity;
        this.amount = amount;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getAmount() { return amount; }
    public void setAmount(int amount) { this.amount = amount; }
}
