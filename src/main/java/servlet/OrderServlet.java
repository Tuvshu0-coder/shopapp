package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.OrderDAO;
import dao.ProductDAO;
import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Delivery;
import model.ExpressDelivery;
import model.Order;
import model.Product;
import model.StandardDelivery;
import model.User;
import util.Validator;

@WebServlet("/order")
public class OrderServlet extends HttpServlet {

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
        request.setAttribute("deliveryList", makeDeliveryList());
        request.getRequestDispatcher("/WEB-INF/order.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        int id = Integer.parseInt(request.getParameter("id"));
        String name = request.getParameter("name");
        String password = request.getParameter("password");
        String quantity = request.getParameter("quantity");
        String deliveryName = request.getParameter("deliveryName");

        try {
            ProductDAO productDAO = new ProductDAO();
            Product product = productDAO.findById(id);
            if (product == null) {
                response.sendRedirect("shop");
                return;
            }

            List<String> errors = Validator.validateOrder(quantity);

            User user = new UserDAO().findByNameAndPassword(name, password);
            if (user == null || !"customer".equals(user.getRole())) {
                errors.add(0, "The name or password is wrong.");
            }

            Delivery delivery = findDelivery(deliveryName);
            if (delivery == null) {
                errors.add("Please choose a delivery method.");
            }

            if (!errors.isEmpty()) {
                request.setAttribute("errors", errors);
                request.setAttribute("product", product);
                request.setAttribute("deliveryList", makeDeliveryList());
                request.setAttribute("name", name);
                request.setAttribute("quantity", quantity);
                request.setAttribute("deliveryName", deliveryName);
                request.getRequestDispatcher("/WEB-INF/order.jsp").forward(request, response);
                return;
            }

            int qty = Integer.parseInt(quantity);
            int amount = product.getPrice() * qty;
            int deliveryFee = delivery.calcFee(amount);

            Order order = new Order(0, product.getId(), product.getName(), product.getPrice(),
                    product.getCategoryId(), user.getId(), qty,
                    delivery.getName(), deliveryFee, null);
            OrderDAO orderDAO = new OrderDAO();
            orderDAO.insert(order);

            productDAO.reduceStock(product.getId(), qty);

            request.setAttribute("orderList", orderDAO.findByUserId(user.getId()));

            order.setUserName(user.getName());
            request.setAttribute("order", order);
            request.getRequestDispatcher("/WEB-INF/orderDone.jsp").forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("shop");
        }
    }

    private List<Delivery> makeDeliveryList() {
        List<Delivery> list = new ArrayList<>();
        list.add(new StandardDelivery());
        list.add(new ExpressDelivery());
        return list;
    }

    private Delivery findDelivery(String deliveryName) {
        for (Delivery d : makeDeliveryList()) {
            if (d.getName().equals(deliveryName)) {
                return d;
            }
        }
        return null;
    }
}
