package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.database.GetAllRentalsDAO;
import it.unipd.dei.webapp.resource.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.Rental;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class RentalsServlet extends AbstractDatabaseServlet {
    /**
     * Displays the rentals page.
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

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("AppUser") == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        AppUser loggedUser = (AppUser) session.getAttribute("AppUser");
        if (loggedUser.getUserRole().getId() < 1) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "You don't have permission to access this page.");
            return;
        }

        try {
            List<Rental> rentals = new GetAllRentalsDAO(getConnection()).access().getOutputParam();
            req.setAttribute("rentals", rentals);
            req.getRequestDispatcher("/WEB-INF/views/rentals.jsp").forward(req, res);

        } catch (SQLException e) {
            LOGGER.error("Unable to fetch rentals.", e);
            req.setAttribute("message", new Message("An error occurred while accessing the database.", "E500", e.getMessage()));
            req.getRequestDispatcher("/WEB-INF/views/rentals.jsp").forward(req, res);

        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }
}