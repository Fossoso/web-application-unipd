package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.database.GetAllCreditsDAO;
import it.unipd.dei.webapp.database.GetAllMovieRolesDAO;
import it.unipd.dei.webapp.resource.Credit;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.MovieRole;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Manages the retrieval and display of the credits associated with a movie.
 * Access is restricted to staff and administrators.
 */
public class StaffCreditsServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        int movieId = -1;

        try {
            movieId = Integer.parseInt(req.getParameter("id"));

            // Database Access: Fetch the movie roles
            List<MovieRole> movieRoles = new GetAllMovieRolesDAO(getConnection()).access().getOutputParam();

            // Database Access: Fetch the movie credits
            List<Credit> credits = new GetAllCreditsDAO(getConnection(), movieId).access().getOutputParam();

            // Success: set attributes and forward to the view
            req.setAttribute("movieId", movieId);
            req.setAttribute("movieRoles", movieRoles);
            req.setAttribute("credits", credits);
            req.getRequestDispatcher("/WEB-INF/views/link-credits-to-movie.jsp").forward(req, res);

        } catch (NumberFormatException e) {
            LOGGER.error("Invalid or missing movie ID.");
            res.sendRedirect(req.getContextPath() + "/auth/staff/movies?error=Invalid+Movie+ID");
        } catch (SQLException e) {
            LOGGER.error("Database error: unable to fetch credits for movie %d.", movieId, e);
            req.setAttribute("message", new Message("An error occurred while accessing the database.", "E500", e.getMessage()));
            req.getRequestDispatcher("/WEB-INF/views/link-credits-to-movie.jsp").forward(req, res);
        } catch (Exception e) {
            LOGGER.error("Unexpected error occurred while retrieving credits.", e);
            res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }
}