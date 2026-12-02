// User = one row of the "users" table (Lesson 13).
// role decides what the person may do:
//   "admin"    -> can log in to the admin pages (LoginServlet checks this)
//   "customer" -> can place orders (OrderServlet checks this)
package model;

public class User {
    private int id;
    private String name;
    private String password; // stored as plain text (a known limitation of this lesson)
    private String role;

    public User(int id, String name, String password, String role) {
        this.id = id;
        this.name = name;
        this.password = password;
        this.role = role;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
