// ProductDAO = "Data Access Object" for the product table.
// ALL SQL about products lives here. Servlets never write SQL; they call these methods.
//
// Pattern used in every method:
//   try (Connection con = ...; PreparedStatement ps = ...) { ... }
//     -> try-with-resources closes con/ps automatically, even if an exception happens.
//   "?" placeholders + ps.setXxx(...) -> values are sent separately from the SQL,
//     which prevents SQL injection (requirement in 要件定義書 6).
//   throws SQLException -> the Servlet catches it and calls e.printStackTrace().
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Product;
import util.DBManager;

public class ProductDAO {

    // Common first part of every SELECT: product joined with category,
    // so each Product also gets its category name ("PC", "Book", ...).
    // "p" and "c" are short names (aliases) for the two tables.
    private static final String SELECT_WITH_CATEGORY =
            "SELECT p.id, p.name, p.price, p.stock, p.category_id, c.name AS category_name "
          + "FROM product p JOIN category c ON p.category_id = c.id ";

    // F-13 (admin Product List): ALL products, including stock 0, in id order.
    public List<Product> findAll() throws SQLException {
        String sql = SELECT_WITH_CATEGORY + "ORDER BY p.id ASC";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return toList(rs);
        }
    }

    // F-14 / F-05 (Product Detail): one product, or null if that id does not exist.
    public Product findById(int id) throws SQLException {
        String sql = SELECT_WITH_CATEGORY + "WHERE p.id = ?";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id); // fill the 1st "?"
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {          // a row was found
                    return toProduct(rs);
                }
                return null;              // no row -> the Servlet redirects back to the list
            }
        }
    }

    // F-15: delete a product. Returns how many rows were deleted (1 = OK, 0 = not found).
    // Orders are NOT affected: orders.product_id has no FOREIGN KEY on purpose.
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM product WHERE id = ?";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate(); // INSERT/UPDATE/DELETE use executeUpdate
        }
    }

    // F-16: add a new product. id is not written: AUTO_INCREMENT decides it.
    public int insert(Product product) throws SQLException {
        String sql = "INSERT INTO product (name, price, stock, category_id) VALUES (?, ?, ?, ?)";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setInt(2, product.getPrice());
            ps.setInt(3, product.getStock());
            ps.setInt(4, product.getCategoryId());
            return ps.executeUpdate();
        }
    }

    // F-01: products the customer can buy (stock 1 or more), in id order.
    // (The Shop screen uses search() instead; this one is handy for Main.)
    public List<Product> findInStock() throws SQLException {
        String sql = SELECT_WITH_CATEGORY + "WHERE p.stock >= 1 ORDER BY p.id ASC";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return toList(rs);
        }
    }

    // F-01 to F-04 (Shop screen): in-stock products, filtered and sorted.
    //   keyword    -> name LIKE '%keyword%'   ("" matches everything)
    //   categoryId -> 0 means "All categories", otherwise only that category
    //   sort       -> "idAsc", "idDesc", "priceAsc", "priceDesc"
    public List<Product> search(String keyword, int categoryId, String sort) throws SQLException {
        // Build the SQL step by step. StringBuilder = a String you can keep adding to.
        StringBuilder sql = new StringBuilder(SELECT_WITH_CATEGORY);
        sql.append("WHERE p.stock >= 1 AND p.name LIKE ? ");
        if (categoryId != 0) {
            sql.append("AND p.category_id = ? ");
        }

        // ORDER BY can NOT use "?" (placeholders are for VALUES, not column names).
        // So we never paste the user's "sort" text into the SQL. Instead, switch turns it
        // into one of 4 fixed strings we wrote ourselves. Unknown values -> default.
        String orderBy;
        switch (sort) {
            case "idDesc":
                orderBy = "p.id DESC";
                break;
            case "priceAsc":
                orderBy = "p.price ASC";
                break;
            case "priceDesc":
                orderBy = "p.price DESC";
                break;
            default: // "idAsc" and anything strange
                orderBy = "p.id ASC";
                break;
        }
        sql.append("ORDER BY ").append(orderBy);

        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            // % = "any characters" in LIKE. "%Mouse%" matches "Wireless Mouse".
            ps.setString(1, "%" + keyword + "%");
            if (categoryId != 0) {
                ps.setInt(2, categoryId); // the 2nd "?" only exists in this case
            }
            try (ResultSet rs = ps.executeQuery()) {
                return toList(rs);
            }
        }
    }

    // F-06: after an order, reduce the stock. No "not enough stock" check
    // (要件定義書 7, No.4: stock can become negative; F-21 is the optional fix).
    public int reduceStock(int id, int quantity) throws SQLException {
        String sql = "UPDATE product SET stock = stock - ? WHERE id = ?";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, id);
            return ps.executeUpdate();
        }
    }

    // ----- helpers (private = only used inside this class) -----

    // Read every row of the ResultSet into a List.
    private List<Product> toList(ResultSet rs) throws SQLException {
        List<Product> list = new ArrayList<>();
        while (rs.next()) {           // move to the next row; false when no rows are left
            list.add(toProduct(rs));
        }
        return list;
    }

    // Turn the CURRENT row into a Product object (column name -> field).
    private Product toProduct(ResultSet rs) throws SQLException {
        Product p = new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("price"),
                rs.getInt("stock"),
                rs.getInt("category_id"));
        p.setCategoryName(rs.getString("category_name")); // from the JOIN
        return p;
    }
}
