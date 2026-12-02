// AdminMenuServlet: S-05 Admin Menu, F-12.  URL: /adminMenu (GET)
// No data needed: it only shows the JSP with links to the admin screens.
// (Even a page with no data goes through a Servlet, because JSPs in WEB-INF
//  can't be opened directly by the browser.)
package servlet;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/adminMenu")
public class AdminMenuServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/adminMenu.jsp").forward(request, response);
    }
}
