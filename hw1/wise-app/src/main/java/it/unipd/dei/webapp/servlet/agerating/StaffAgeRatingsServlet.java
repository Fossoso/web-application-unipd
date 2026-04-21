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
 */
public class StaffAgeRatingsServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        LOGGER.info("Showing Age Ratings administration page.");

        try {
            // 1. Process potential alerts from previous redirects (PRG pattern)
            String errorParam = req.getParameter("error");
            if (errorParam != null && !errorParam.trim().isEmpty()) {
                // If there's an error in the URL, attach it as a standard Message resource
                req.setAttribute("message", new Message(errorParam, "E400", null));
            }

            String successParam = req.getParameter("success");
            if (successParam != null && !successParam.trim().isEmpty()) {
                // If the param is literally just "true" from an older implementation, translate it
                if ("true".equals(successParam)) {
                    successParam = "Operation completed successfully.";
                }
                // Pass the custom success string to the JSP
                req.setAttribute("message", new Message(successParam));
            }

            // Database Access: Fetch the ratings
            List<AgeRating> ratings = new GetAllAgeRatingsDAO(getConnection()).access().getOutputParam();

            // Success: set attributes and forward to the view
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