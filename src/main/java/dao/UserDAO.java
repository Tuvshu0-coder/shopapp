// UserDAO: reads the users table (Lesson 13).
// Used by LoginServlet (admin) and OrderServlet (customer).
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.User;
import util.DBManager;

public class UserDAO {

    // Find the user whose name AND password match. null = wrong name or password.
    // This method does NOT check the role; the Servlet decides
    // ("admin" for the admin pages, "customer" for ordering).
    //
    // Why placeholders matter here: if we pasted the text into the SQL, typing
    //   ' OR '1'='1
    // as the password could log in without knowing it (SQL injection).
    public User findByNameAndPassword(String name, String password) throws SQLException {
        String sql = "SELECT id, name, password, role FROM users WHERE name = ? AND password = ?";
        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("password"),
                            rs.getString("role"));
                }
                return null;
            }
        }
    }
}
