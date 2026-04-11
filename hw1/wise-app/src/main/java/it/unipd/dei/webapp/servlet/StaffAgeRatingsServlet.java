package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.database.GetAllAgeRatingsDAO;
import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Manages the retrieval and display of age ratings.
 * Access is restricted to administrators only.
 */
public class StaffAgeRatingsServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        try {

            // Database Access: Fetch the ratings
            List<AgeRating> ratings = new GetAllAgeRatingsDAO(getConnection()).access().getOutputParam();

            // Success: set attributes and forward to the view
            req.setAttribute("ratings", ratings);
            req.getRequestDispatcher("/WEB-INF/views/age-ratings.jsp").forward(req, res);

        } catch (SQLException e) {
            LOGGER.error("Unable to fetch age ratings.", e);
            req.setAttribute("message", new Message("An error occurred while accessing the database.", "E500", e.getMessage()));
        } catch (Exception e) {
            LOGGER.error("Unexpected error occurred while processing age ratings request.", e);
            res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }
}