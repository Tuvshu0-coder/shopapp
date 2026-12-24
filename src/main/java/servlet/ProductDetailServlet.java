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
            int id = Integer.parseInt(request.getParameter("id"));
            product = new ProductDAO().findById(id);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (product == null) {
            response.sendRedirect("products");
            return;
        }

        request.setAttribute("product", product);
        request.getRequestDispatcher("/WEB-INF/productDetail.jsp").forward(request, response);
    }
}
