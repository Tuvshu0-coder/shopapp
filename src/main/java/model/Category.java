// Category = one row of the "category" table (PC, Book, Food, Clothes). Used from Lesson 11.
// Used to fill the <select> boxes on the Add Product and Shop screens.
package model;

public class Category {
    private int id;
    private String name;

    public Category(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
