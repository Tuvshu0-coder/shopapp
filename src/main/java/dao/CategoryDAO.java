// CategoryDAO: reads the category table (Lesson 11).
// Only one method: the list for the <select> boxes (Add Product, Shop).
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Category;
import util.DBManager;

public class CategoryDAO {

    // All categories in id order: PC(1), Book(2), Food(3), Clothes(4).
    public List<Category> findAll() throws SQLException {
        String sql = "SELECT id, name FROM category ORDER BY id ASC";
        List<Category> list = new ArrayList<>();
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(rs.getInt("id"), rs.getString("name")));
            }
        }
        return list;
    }
}
