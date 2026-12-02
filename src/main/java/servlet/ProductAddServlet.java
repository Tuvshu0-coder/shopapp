// ProductAddServlet: S-03 Add Product (admin), F-16.  URL: /productAdd
//   GET  -> show the empty form
//   POST -> check the input; errors -> show the form again WITH the typed values,
//           OK -> save and redirect to the list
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

        // 1. Read the form. Everything is a String, even price and stock.
        String name = request.getParameter("name");
        String categoryId = request.getParameter("categoryId");
        String price = request.getParameter("price");
        String stock = request.getParameter("stock");

        // 2. Check. An empty list = no mistakes.
        List<String> errors = Validator.validateProduct(name, price, stock);

        // 3. Mistakes -> show the form again with the messages and what the user typed
        //    (so they don't have to type everything again).
        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("name", name);
            request.setAttribute("categoryId", categoryId);
            request.setAttribute("price", price);
            request.setAttribute("stock", stock);
            showForm(request, response);
            return;
        }

        // 4. OK -> now parseInt is safe (Validator already checked they are numbers).
        try {
            Product product = new Product(0, name,
                    Integer.parseInt(price),
                    Integer.parseInt(stock),
                    Integer.parseInt(categoryId));
            new ProductDAO().insert(product);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // 5. Redirect to the list (lesson rule: after add/delete/update -> redirect).
        response.sendRedirect("products");
    }

    // Used by doGet AND by doPost-with-errors: both need the category <select> filled.
    // private = a helper only this class uses (avoids writing the same code twice).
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
