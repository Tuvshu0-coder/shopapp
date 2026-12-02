// ProductDetailServlet: S-02 Product Detail (admin), F-14.  URL: /productDetail?id=1 (GET)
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

@WebServlet("/productDetail")
public class ProductDetailServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Product product = null;
        try {
            // "?id=1" in the URL -> getParameter("id") returns the String "1" -> int 1
            int id = Integer.parseInt(request.getParameter("id"));
            product = new ProductDAO().findById(id);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // No such product (e.g. already deleted) -> go back to the list.
        // sendRedirect tells the BROWSER to open a new URL (2nd request).
        if (product == null) {
            response.sendRedirect("products");
            return; // stop here, don't also forward
        }

        request.setAttribute("product", product);
        request.getRequestDispatcher("/WEB-INF/productDetail.jsp").forward(request, response);
    }
}
