package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String name = request.getParameter("name");
        String password = request.getParameter("password");

        User user = null;
        try {
            user = new UserDAO().findByNameAndPassword(name, password);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (user != null && "admin".equals(user.getRole())) {
            response.sendRedirect("adminMenu");
            return;
        }

        List<String> errors = new ArrayList<>();
        errors.add("The name or password is wrong.");
        request.setAttribute("errors", errors);
        request.setAttribute("name", name);
        request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
    }
}
