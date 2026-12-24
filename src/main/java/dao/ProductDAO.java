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

    private static final String SELECT_WITH_CATEGORY =
            "SELECT p.id, p.name, p.price, p.stock, p.category_id, c.name AS category_name "
          + "FROM product p JOIN category c ON p.category_id = c.id ";

    public List<Product> findAll() throws SQLException {
        String sql = SELECT_WITH_CATEGORY + "ORDER BY p.id ASC";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return toList(rs);
        }
    }

    public Product findById(int id) throws SQLException {
        String sql = SELECT_WITH_CATEGORY + "WHERE p.id = ?";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toProduct(rs);
                }
                return null;
            }
        }
    }

    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM product WHERE id = ?";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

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

    public List<Product> findInStock() throws SQLException {
        String sql = SELECT_WITH_CATEGORY + "WHERE p.stock >= 1 ORDER BY p.id ASC";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return toList(rs);
        }
    }

    public List<Product> search(String keyword, int categoryId, String sort) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_WITH_CATEGORY);
        sql.append("WHERE p.stock >= 1 AND p.name LIKE ? ");
        if (categoryId != 0) {
            sql.append("AND p.category_id = ? ");
        }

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
            default:
                orderBy = "p.id ASC";
                break;
        }
        sql.append("ORDER BY ").append(orderBy);

        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setString(1, "%" + keyword + "%");
            if (categoryId != 0) {
                ps.setInt(2, categoryId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return toList(rs);
            }
        }
    }

    public int reduceStock(int id, int quantity) throws SQLException {
        String sql = "UPDATE product SET stock = stock - ? WHERE id = ?";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, id);
            return ps.executeUpdate();
        }
    }

    private List<Product> toList(ResultSet rs) throws SQLException {
        List<Product> list = new ArrayList<>();
        while (rs.next()) {
            list.add(toProduct(rs));
        }
        return list;
    }

    private Product toProduct(ResultSet rs) throws SQLException {
        Product p = new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("price"),
                rs.getInt("stock"),
                rs.getInt("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        return p;
    }
}
