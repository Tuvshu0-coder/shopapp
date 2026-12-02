// ProductListServlet: S-01 Product List (admin), F-13.  URL: /products (GET)
//
// The basic MVC flow that every Servlet in this project follows:
//   1. Controller (this Servlet) receives the request
//   2. asks the Model (DAO) for data
//   3. puts the data into the request ("setAttribute" = hand it over)
//   4. forwards to the View (JSP) which turns it into HTML
package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Product;

// @WebServlet("/products") = when the browser opens .../shopapp/products, Tomcat calls this class.
@WebServlet("/products")
public class ProductListServlet extends HttpServlet {

    // doGet = runs when the browser sends a GET request (opening a link / typing the URL).
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // 1. get all products (stock 0 included) from the DAO
            ProductDAO dao = new ProductDAO();
            List<Product> productList = dao.findAll();

            // 2. hand the list to the JSP under the name "productList"
            request.setAttribute("productList", productList);
        } catch (SQLException e) {
            // Lesson rule: print the error to the console. (The page then shows "no products".)
            e.printStackTrace();
        }
        // 3. forward = let the JSP draw the page. The browser's URL stays /products.
        //    JSPs are inside WEB-INF so the browser can't open them directly.
        request.getRequestDispatcher("/WEB-INF/productList.jsp").forward(request, response);
    }
}
