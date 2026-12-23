// OrderDAO: the orders table (Lesson 15) and the sales report queries (Lesson 16).
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Order;
import model.Sales;
import util.DBManager;

public class OrderDAO {

    // F-06/F-07: save a new order. id and ordered_at are not written:
    // AUTO_INCREMENT and DEFAULT CURRENT_TIMESTAMP fill them.
    public int insert(Order order) throws SQLException {
        String sql = "INSERT INTO orders (product_id, product_name, price, category_id, user_id, "
                   + "quantity, delivery_name, delivery_fee) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, order.getProductId());
            ps.setString(2, order.getProductName());
            ps.setInt(3, order.getPrice());
            ps.setInt(4, order.getCategoryId());
            ps.setInt(5, order.getUserId());
            ps.setInt(6, order.getQuantity());
            ps.setString(7, order.getDeliveryName());
            ps.setInt(8, order.getDeliveryFee());
            return ps.executeUpdate();
        }
    }

    // F-08 (Order History on the Order Complete screen): one customer's orders, newest first.
    public List<Order> findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY id DESC";
        List<Order> list = new ArrayList<>();
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toOrder(rs));
                }
            }
        }
        return list;
    }

    // F-17 (admin Order List): everyone's orders, newest first,
    // JOINed with users to get the customer's name.
    public List<Order> findAll() throws SQLException {
        String sql = "SELECT o.*, u.name AS user_name "
                   + "FROM orders o JOIN users u ON o.user_id = u.id "
                   + "ORDER BY o.id DESC";
        List<Order> list = new ArrayList<>();
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order order = toOrder(rs);
                order.setUserName(rs.getString("user_name"));
                list.add(order);
            }
        }
        return list;
    }

    // F-18 "By Product": GROUP BY = make one row per product name,
    // SUM(...) adds up the rows in each group. Sorted by product ID (same order as the
    // product list; total test No.33 expects Wireless Mouse before Milk Tea).
    // Uses the COPIED product_name, so deleted products still appear.
    public List<Sales> sumByProduct() throws SQLException {
        String sql = "SELECT product_name AS name, SUM(quantity) AS quantity, "
                   + "SUM(price * quantity) AS amount "
                   + "FROM orders GROUP BY product_name ORDER BY MIN(product_id)";
        return toSalesList(sql);
    }

    // F-18 "By Category": JOIN category to turn category_id into a name,
    // one row per category, in category id order.
    public List<Sales> sumByCategory() throws SQLException {
        String sql = "SELECT c.name AS name, SUM(o.quantity) AS quantity, "
                   + "SUM(o.price * o.quantity) AS amount "
                   + "FROM orders o JOIN category c ON o.category_id = c.id "
                   + "GROUP BY c.id, c.name ORDER BY c.id";
        return toSalesList(sql);
    }

    // F-18 "Total sales": sum of price x quantity of ALL orders (delivery fee NOT included).
    // SUM of zero rows is NULL in SQL, so COALESCE(..., 0) turns it into 0.
    public int sumAll() throws SQLException {
        String sql = "SELECT COALESCE(SUM(price * quantity), 0) AS total FROM orders";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next(); // an aggregate query always returns exactly one row
            return rs.getInt("total");
        }
    }

    // ----- helpers -----

    // Run a GROUP BY query whose columns are named name / quantity / amount.
    private List<Sales> toSalesList(String sql) throws SQLException {
        List<Sales> list = new ArrayList<>();
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Sales(rs.getString("name"), rs.getInt("quantity"), rs.getInt("amount")));
            }
        }
        return list;
    }

    // Current row -> Order. ordered_at is read as a String ("2026-10-01 10:15:00").
    private Order toOrder(ResultSet rs) throws SQLException {
        return new Order(
                rs.getInt("id"),
                rs.getInt("product_id"),
                rs.getString("product_name"),
                rs.getInt("price"),
                rs.getInt("category_id"),
                rs.getInt("user_id"),
                rs.getInt("quantity"),
                rs.getString("delivery_name"),
                rs.getInt("delivery_fee"),
                rs.getString("ordered_at"));
    }
}
