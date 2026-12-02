// OrderServlet: S-08 Order and S-09 Order Complete, F-06 to F-08.  URL: /order
//   GET  /order?id=1 -> show the order form for that product
//   POST /order      -> check, save the order, reduce stock, show "Thank you" + history
//
// The biggest Servlet in the project. It uses POLYMORPHISM with Delivery:
// it only ever holds a "Delivery" variable and calls delivery.calcFee(...);
// whether that is Standard or Express is decided by the object itself.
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
        request.setAttribute("deliveryList", makeDeliveryList()); // for the Delivery <select>
        request.getRequestDispatcher("/WEB-INF/order.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        // ① Read the form (id is a hidden field) and load the product again from the DB
        //    (never trust a price sent by the browser).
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

            // ② Quantity check (M-09) from the Validator.
            List<String> errors = Validator.validateOrder(quantity);

            // ③ Name/password check needs the DB, so it's done here.
            //    Must exist AND be a "customer" (an admin can't order). add(0, ...) puts
            //    M-08 FIRST so the messages appear in M-08, M-09, M-10 order.
            User user = new UserDAO().findByNameAndPassword(name, password);
            if (user == null || !"customer".equals(user.getRole())) {
                errors.add(0, "The name or password is wrong.");     // M-08
            }

            // ④ Find the Delivery object for the chosen name ("Standard"/"Express").
            Delivery delivery = findDelivery(deliveryName);
            if (delivery == null) {
                errors.add("Please choose a delivery method.");      // M-10
            }

            // ⑤ Any mistake -> back to the order form, keeping name/quantity/delivery
            //    (NOT the password - screen spec 2.1).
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

            // ⑥ Calculate the fee. POLYMORPHISM: we don't know (or care) which class
            //    "delivery" really is; Java calls the right calcFee automatically.
            int qty = Integer.parseInt(quantity);
            int amount = product.getPrice() * qty;
            int deliveryFee = delivery.calcFee(amount);

            // ⑦ Build the Order, COPYING the product's name/price/category and the delivery
            //    name/fee as they are NOW (so later changes don't rewrite history).
            Order order = new Order(0, product.getId(), product.getName(), product.getPrice(),
                    product.getCategoryId(), user.getId(), qty,
                    delivery.getName(), deliveryFee, null);
            OrderDAO orderDAO = new OrderDAO();
            orderDAO.insert(order);

            // ⑧ Reduce the stock by the ordered quantity.
            productDAO.reduceStock(product.getId(), qty);

            // ⑨ The customer's order history (newest first, includes this order).
            request.setAttribute("orderList", orderDAO.findByUserId(user.getId()));

            // ⑩ Show the "Thank you" page. FORWARD, not redirect: a redirect would start a
            //    new request and lose the attributes we just set.
            //    Side effect (要件定義書 7, No.3): pressing F5 here sends the POST again
            //    and places the same order twice.
            order.setUserName(user.getName());
            request.setAttribute("order", order);
            request.getRequestDispatcher("/WEB-INF/orderDone.jsp").forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("shop");
        }
    }

    // All delivery methods. The list type is List<Delivery> (the PARENT type), so it can
    // hold both a StandardDelivery and an ExpressDelivery.
    private List<Delivery> makeDeliveryList() {
        List<Delivery> list = new ArrayList<>();
        list.add(new StandardDelivery());
        list.add(new ExpressDelivery());
        return list;
    }

    // Find the Delivery whose name equals what the form sent. null = not found
    // (e.g. someone edited the HTML and sent "Rocket").
    private Delivery findDelivery(String deliveryName) {
        for (Delivery d : makeDeliveryList()) {
            if (d.getName().equals(deliveryName)) {
                return d;
            }
        }
        return null;
    }
}
