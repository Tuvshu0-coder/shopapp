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

    public List<Sales> sumByProduct() throws SQLException {
        String sql = "SELECT product_name AS name, SUM(quantity) AS quantity, "
                   + "SUM(price * quantity) AS amount "
                   + "FROM orders GROUP BY product_name ORDER BY MIN(product_id)";
        return toSalesList(sql);
    }

    public List<Sales> sumByCategory() throws SQLException {
        String sql = "SELECT c.name AS name, SUM(o.quantity) AS quantity, "
                   + "SUM(o.price * o.quantity) AS amount "
                   + "FROM orders o JOIN category c ON o.category_id = c.id "
                   + "GROUP BY c.id, c.name ORDER BY c.id";
        return toSalesList(sql);
    }

    public int sumAll() throws SQLException {
        String sql = "SELECT COALESCE(SUM(price * quantity), 0) AS total FROM orders";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt("total");
        }
    }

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
