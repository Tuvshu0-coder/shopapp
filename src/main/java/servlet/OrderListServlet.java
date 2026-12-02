// OrderListServlet: S-10 Order List (admin), F-17.  URL: /orders (GET)
// Everyone's orders, newest first, with the customer's name (JOIN in OrderDAO.findAll).
package servlet;

import java.io.IOException;
import java.sql.SQLException;

import dao.OrderDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/orders")
public class OrderListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("orderList", new OrderDAO().findAll());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        request.getRequestDispatcher("/WEB-INF/orderList.jsp").forward(request, response);
    }
}
