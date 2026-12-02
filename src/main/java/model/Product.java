// Product = one row of the "product" table, as a Java object (Lesson 10).
//
// OOP point: ENCAPSULATION. All fields are private; other classes read/change them only
// through getters/setters. JSP's ${product.name} actually calls getName().
package model;

public class Product {
    private int id;              // product.id (AUTO_INCREMENT)
    private String name;         // product.name
    private int price;           // product.price
    private int stock;           // product.stock (how many the shop has)
    private int categoryId;      // product.category_id (FOREIGN KEY -> category.id)
    private String categoryName; // NOT a product column: comes from JOIN with category

    // When adding a new product, pass id = 0 (MySQL decides the real id).
    // categoryName is not in the constructor; the DAO sets it with setCategoryName.
    public Product(int id, String name, int price, int stock, int categoryId) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.categoryId = categoryId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
}
