package it.unipd.dei.webapp.servlet.agerating;

import it.unipd.dei.webapp.database.agerating.GetAllAgeRatingsDAO;
import it.unipd.dei.webapp.resource.movie.AgeRating;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Manages the retrieval and display of age ratings.
 * Access is restricted to administrators only.
 * @author Wise Team
 * @version 1.0
 * @since 1.0
 */
public class StaffAgeRatingsServlet extends AbstractDatabaseServlet {

    /**
     * Handles the HTTP GET request to list all age ratings.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        LOGGER.info("Showing age ratings administration page.");

        try {
            // Check for PRG redirects containing alerts
            String errorParam = req.getParameter("error");
            if (errorParam != null && !errorParam.trim().isEmpty()) {
                req.setAttribute("message", new Message(errorParam, "E400", null));
            }

            String successParam = req.getParameter("success");
            if (successParam != null && !successParam.trim().isEmpty()) {
                if ("true".equals(successParam)) {
                    successParam = "Operation completed successfully.";
                }
                req.setAttribute("message", new Message(successParam));
            }

            // Database Access: Fetch the ratings
            List<AgeRating> ratings = new GetAllAgeRatingsDAO(getConnection()).access().getOutputParam();

            req.setAttribute("ratings", ratings);
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/age-ratings/age-ratings.jsp").forward(req, res);

        } catch (SQLException e) {
            LOGGER.error("Unable to fetch age ratings from the database.", e);
            req.setAttribute("message", new Message("Unexpected database error occurred while retrieving age ratings.", 
            "E500", null));
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/age-ratings/age-ratings.jsp").forward(req, res);
        } catch (Exception e) {
            LOGGER.error("Unexpected error occurred while retrieving age ratings.", e);
            res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }
}