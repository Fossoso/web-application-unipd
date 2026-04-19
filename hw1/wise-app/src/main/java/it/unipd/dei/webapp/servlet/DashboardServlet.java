package it.unipd.dei.webapp.servlet;

import java.io.IOException;

import it.unipd.dei.webapp.resource.LogContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Manages access to the dashboard.
 */
public class DashboardServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());

        req.getRequestDispatcher("/WEB-INF/views/auth/staff/dashboard.jsp").forward(req, res);
    }
}
