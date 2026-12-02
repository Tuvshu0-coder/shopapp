// SalesServlet: S-11 Sales Report (admin), F-18.  URL: /sales (GET)
// Three queries: total, by product, by category. Delivery fees are NOT counted as sales.
package servlet;

import java.io.IOException;
import java.sql.SQLException;

import dao.OrderDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/sales")
public class SalesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            OrderDAO dao = new OrderDAO();
            request.setAttribute("totalSales", dao.sumAll());
            request.setAttribute("productSales", dao.sumByProduct());
            request.setAttribute("categorySales", dao.sumByCategory());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        request.getRequestDispatcher("/WEB-INF/sales.jsp").forward(request, response);
    }
}
