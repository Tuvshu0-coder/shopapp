// DBManager (distributed file from the lesson zip)
// The ONE place that knows how to connect to the database "shopdb".
// Every DAO calls DBManager.getConnection() instead of writing the URL/user/password itself.
package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBManager {
    // Connection information for shopdb.
    // "static final" = constant. URL format: jdbc:mysql://<host>:<port>/<database>
    private static final String URL = "jdbc:mysql://localhost:3306/shopdb";
    private static final String USER = "root";
    // The lesson zip uses "root". Changed to YOUR MySQL root password (same as Lesson9).
    private static final String PASSWORD = "mPcfw.Dn$1W.l";

    // Return a connection to the database.
    // "static" -> call it with the class name: DBManager.getConnection() (no "new").
    // "throws SQLException" -> if connecting fails, the caller must catch it.
    public static Connection getConnection() throws SQLException {
        try {
            // Load the JDBC driver (needed in a web application: Tomcat may not
            // register it automatically).
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            // Jar missing -> wrap it so callers only deal with SQLException.
            throw new SQLException("JDBC driver not found.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
