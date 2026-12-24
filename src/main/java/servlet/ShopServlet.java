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
        String keyword = request.getParameter("keyword");
        String categoryId = request.getParameter("categoryId");
        String sort = request.getParameter("sort");
        if (keyword == null) keyword = "";
        if (categoryId == null) categoryId = "0";
        if (sort == null) sort = "idAsc";

        List<Product> productList = new ArrayList<>();
        try {
            productList = new ProductDAO().search(keyword, Integer.parseInt(categoryId), sort);
            request.setAttribute("categoryList", new CategoryDAO().findAll());
        } catch (SQLException e) {
            e.printStackTrace();
        }

        request.setAttribute("productList", productList);
        request.setAttribute("count", productList.size());
        request.setAttribute("keyword", keyword);
        request.setAttribute("categoryId", categoryId);
        request.setAttribute("sort", sort);
        request.getRequestDispatcher("/WEB-INF/shop.jsp").forward(request, response);
    }
}
