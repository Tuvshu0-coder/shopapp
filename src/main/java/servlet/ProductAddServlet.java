package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import dao.CategoryDAO;
import dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Product;
import util.Validator;

@WebServlet("/productAdd")
public class ProductAddServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String name = request.getParameter("name");
        String categoryId = request.getParameter("categoryId");
        String price = request.getParameter("price");
        String stock = request.getParameter("stock");

        List<String> errors = Validator.validateProduct(name, price, stock);

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("name", name);
            request.setAttribute("categoryId", categoryId);
            request.setAttribute("price", price);
            request.setAttribute("stock", stock);
            showForm(request, response);
            return;
        }

        try {
            Product product = new Product(0, name,
                    Integer.parseInt(price),
                    Integer.parseInt(stock),
                    Integer.parseInt(categoryId));
            new ProductDAO().insert(product);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        response.sendRedirect("products");
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("categoryList", new CategoryDAO().findAll());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        request.getRequestDispatcher("/WEB-INF/productAdd.jsp").forward(request, response);
    }
}
