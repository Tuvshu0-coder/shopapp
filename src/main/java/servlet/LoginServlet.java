// LoginServlet: S-04 Admin Login, F-11.  URL: /login
//   GET  -> show the login form
//   POST -> name + password match AND role is "admin" -> redirect to /adminMenu
//           otherwise -> show the form again with M-08 and the typed name (not the password)
//
// LIMITATION (要件定義書 7, No.1): no session is used, so the server does not REMEMBER
// that you logged in. Typing /adminMenu directly also works. The login is only a "door".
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

        // Found AND an admin -> OK. "admin".equals(...) is safe even if getRole() were null.
        if (user != null && "admin".equals(user.getRole())) {
            response.sendRedirect("adminMenu");
            return;
        }

        // Wrong name/password, OR a customer trying to log in as admin -> same message.
        // (Not saying WHICH part was wrong makes guessing harder.)
        List<String> errors = new ArrayList<>();
        errors.add("The name or password is wrong."); // M-08
        request.setAttribute("errors", errors);
        request.setAttribute("name", name);
        request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
    }
}
