// ProductDeleteServlet: Delete button on S-02, F-15.  URL: /productDelete (POST)
//
// POST (not GET) because it CHANGES data. The id comes from <input type="hidden" name="id">.
// After the change -> REDIRECT to the list (Post/Redirect/Get), so pressing F5 on the
// list does not send the delete again.
package servlet;

import java.io.IOException;
import java.sql.SQLException;

import dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/productDelete")
public class ProductDeleteServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8"); // lesson rule: first line of every doPost
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            new ProductDAO().delete(id);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        response.sendRedirect("products");
    }
}
