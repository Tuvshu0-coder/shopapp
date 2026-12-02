// Main: checks the DAO methods in the CONSOLE, before building any web page.
// Lesson rule (機能設計書 2.2): "after making a model class, call the DAO from Main
// to confirm it works". Right-click -> Run 'Main.main()'.
//
// It READS data, except delete(8) (worksheet 11, STEP 5): run sql/shopdb_setup.sql afterwards.
// The Delivery part needs no database at all: it just shows polymorphism in action.
package main;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.CategoryDAO;
import dao.OrderDAO;
import dao.ProductDAO;
import dao.UserDAO;
import model.Category;
import model.Delivery;
import model.ExpressDelivery;
import model.Order;
import model.Product;
import model.Sales;
import model.StandardDelivery;
import model.User;

public class Main {

    public static void main(String[] args) {
        // ----- Delivery (OOP: abstract class + inheritance + polymorphism) -----
        System.out.println("=== Delivery fees ===");
        List<Delivery> deliveries = new ArrayList<>();   // parent type...
        deliveries.add(new StandardDelivery());          // ...holds child objects
        deliveries.add(new ExpressDelivery());
        for (Delivery d : deliveries) {
            // Same call, different result depending on the real class:
            System.out.println(d.getName() + ": amount 45000 -> fee " + d.calcFee(45000)
                    + ", amount 90000 -> fee " + d.calcFee(90000));
        }

        try {
            ProductDAO productDAO = new ProductDAO();

            System.out.println("\n=== ProductDAO.findAll() ===");
            for (Product p : productDAO.findAll()) {
                System.out.println(p.getId() + " " + p.getName() + " " + p.getCategoryName()
                        + " " + p.getPrice() + " stock:" + p.getStock());
            }

            System.out.println("\n=== ProductDAO.findById(1) ===");
            Product p1 = productDAO.findById(1);
            System.out.println(p1 == null ? "not found" : p1.getName());

            System.out.println("\n=== ProductDAO.findById(100) (should be null) ===");
            Product p100 = productDAO.findById(100);
            System.out.println(p100 == null ? "There is no product with the specified ID." : p100.getName());


            UserDAO userDAO = new UserDAO();
            String[][] tests = {{"admin", "admin"},{"user","user"},{"admin","wrong"}};

            for(String[] t : tests) {
                User u = userDAO.findByNameAndPassword(t[0], t[1]);
                if (u != null){
                    System.out.println("role:" + u.getRole());
                }else{
                    System.out.println("There is no user with the name or password.");
                }
            }
            List<Product> inStock = productDAO.findInStock();
            System.out.println(inStock.size() + " products in stock");
            for(Product p : inStock){
                System.out.println(p.getName());
            }

            // STEP 5: this DELETES Wool Socks (id 8). Run sql/shopdb_setup.sql afterwards to restore it.
            // Running Main twice prints result:0 the 2nd time (already deleted).

            System.out.println("\n=== ProductDAO.delete(8) ===");
            System.out.println("result:" + productDAO.delete(8));

            System.out.println("\n=== ProductDAO.findInStock() (English Dictionary has stock 0) ===");
            for (Product p : productDAO.findInStock()) {
                System.out.println(p.getId() + " " + p.getName());
            }

            System.out.println("\n=== ProductDAO.search(\"o\", 0, \"priceDesc\") ===");
            for (Product p : productDAO.search("o", 0, "priceDesc")) {
                System.out.println(p.getName() + " " + p.getPrice());
            }

            System.out.println("\n=== UserDAO.findByNameAndPassword ===");
            User admin = userDAO.findByNameAndPassword("admin", "admin");
            System.out.println("admin/admin -> " + (admin == null ? "null" : admin.getRole()));
            System.out.println("admin/wrong -> " + userDAO.findByNameAndPassword("admin", "wrong"));

            OrderDAO orderDAO = new OrderDAO();
            System.out.println("\n=== OrderDAO.findAll() ===");
            for (Order o : orderDAO.findAll()) {
                System.out.println(o.getId() + " " + o.getOrderedAt() + " " + o.getUserName() + " "
                        + o.getProductName() + " x" + o.getQuantity() + " total:" + o.getTotal());
            }

            System.out.println("\n=== OrderDAO sales ===");
            System.out.println("sumAll: " + orderDAO.sumAll());
            for (Sales s : orderDAO.sumByProduct()) {
                System.out.println("  product  " + s.getName() + " " + s.getQuantity() + " " + s.getAmount());
            }
            for (Sales s : orderDAO.sumByCategory()) {
                System.out.println("  category " + s.getName() + " " + s.getQuantity() + " " + s.getAmount());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Lesson 12, STEP 4: CategoryDAO.findAll()
        System.out.println("\n=== CategoryDAO.findAll() ===");
        try {
            for (Category c : new CategoryDAO().findAll()) {
                System.out.println(c.getId() + ":" + c.getName());
            }
        } catch (SQLException e) {
            System.out.println("Failed to get the category list.");
            e.printStackTrace();
        }

        // Lesson 12, STEP 4: ProductDAO.insert(). Adds a Desk Lamp every run;
        // run sql/shopdb_setup.sql to reset.
        System.out.println("\n=== ProductDAO.insert() ===");
        try {
            System.out.println("result:" + new ProductDAO().insert(new Product(0, "Desk Lamp", 30000, 4, 1)));
        } catch (SQLException e) {
            System.out.println("Failed to add the product.");
            e.printStackTrace();
        }
    }
}
