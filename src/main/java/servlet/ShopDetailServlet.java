// ShopDetailServlet: S-07 Product Detail for customers, F-05.  URL: /shopDetail?id=1 (GET)
// Same idea as ProductDetailServlet, but goes back to /shop and uses the customer JSP
// (orange, with an "Order" button instead of "Delete").
package servlet;

import java.io.IOException;
import java.sql.SQLException;

import dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Product;

@WebServlet("/shopDetail")
public class ShopDetailServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Product product = null;
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            product = new ProductDAO().findById(id);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (product == null) {
            response.sendRedirect("shop");
            return;
        }

        request.setAttribute("product", product);
        request.getRequestDispatcher("/WEB-INF/shopDetail.jsp").forward(request, response);
    }
}
