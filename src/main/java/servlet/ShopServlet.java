// ShopServlet: S-06 Shop (the customer's first screen), F-01 to F-04.  URL: /shop (GET)
// Keyword search + category filter + sort, all at the same time.
// The form uses GET, so the conditions appear in the URL, e.g.
//   /shop?keyword=mouse&categoryId=1&sort=priceAsc
package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.CategoryDAO;
import dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Product;

@WebServlet("/shop")
public class ShopServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 1. Read the conditions. On the very first visit there is no form yet,
        //    so getParameter returns null -> use the defaults.
        String keyword = request.getParameter("keyword");
        String categoryId = request.getParameter("categoryId");
        String sort = request.getParameter("sort");
        if (keyword == null) keyword = "";           // "" = no keyword condition
        if (categoryId == null) categoryId = "0";    // "0" = All categories
        if (sort == null) sort = "idAsc";            // ID: low to high

        List<Product> productList = new ArrayList<>();
        try {
            // 2. Search (only stock >= 1). 3. Categories for the <select>.
            productList = new ProductDAO().search(keyword, Integer.parseInt(categoryId), sort);
            request.setAttribute("categoryList", new CategoryDAO().findAll());
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // 4. Hand everything to the JSP. keyword/categoryId/sort are sent back so the
        //    form still shows what the user chose (screen spec: "conditions are kept").
        request.setAttribute("productList", productList);
        request.setAttribute("count", productList.size()); // for "N products found." (M-02)
        request.setAttribute("keyword", keyword);
        request.setAttribute("categoryId", categoryId);
        request.setAttribute("sort", sort);
        request.getRequestDispatcher("/WEB-INF/shop.jsp").forward(request, response);
    }
}
