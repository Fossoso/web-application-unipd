package it.unipd.dei.webapp.servlet.users;

import it.unipd.dei.webapp.database.authentication.GetAllProfilesDAO;
import it.unipd.dei.webapp.resource.authentication.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class ProfilesServlet extends AbstractDatabaseServlet {
    /**
     * Displays the profiles page.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @throws ServletException if any error occurs.
     * @throws IOException      if any error occurs.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        // check that the user is logged in and has appropriate role
        AppUser loggedUser = (AppUser) req.getAttribute("AppUser");
        if (loggedUser == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (loggedUser.getUserRole().getId() < 1) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "You don't have permission to access this page.");
            return;
        }

        try {
            List<AppUser> users = new GetAllProfilesDAO(getConnection()).access().getOutputParam();
            req.setAttribute("users", users);
            req.getRequestDispatcher("/WEB-INF/views/profiles.jsp").forward(req, res);

        } catch (SQLException e) {
            LOGGER.error("Unable to fetch users.", e);
            req.setAttribute("message", new Message("An error occurred while accessing the database.", "E500", e.getMessage()));
            req.getRequestDispatcher("/WEB-INF/views/profiles.jsp").forward(req, res);

        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }
}
