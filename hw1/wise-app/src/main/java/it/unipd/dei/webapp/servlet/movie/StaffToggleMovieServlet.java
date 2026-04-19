package it.unipd.dei.webapp.servlet.movie;

import java.io.IOException;
import java.sql.SQLException;

import it.unipd.dei.webapp.database.movie.SearchMovieByIdDAO;
import it.unipd.dei.webapp.database.movie.ToggleMovieStatusDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.movie.Movie;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Toggle a movie in the system.
 */
public final class StaffToggleMovieServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());

        try {
            String idParam = req.getParameter("id");
            if (idParam == null || idParam.trim().isEmpty()) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/movies?error=Missing+Movie+ID");
                return;
            }

            int movieId = Integer.parseInt(idParam);
            Movie movie = new SearchMovieByIdDAO(getConnection(), movieId).access().getOutputParam();

            if (movie == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/movies?error=Movie+not+found");
                return;
            }

            req.setAttribute("movie", movie);
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/movies/toggle-movie.jsp").forward(req, res);

        } catch (NumberFormatException e) {
            LOGGER.error("Error while loading movie for activation/deactivation. Invalid ID.");
            res.sendRedirect(req.getContextPath() + "/auth/staff/movies?error=Invalid+Movie+ID");
        } catch (SQLException e) {
            LOGGER.error("Database error while loading movie for deactivation.", e);
            res.sendRedirect(req.getContextPath() + "/auth/staff/movies?error=Database+error");
        } finally {
            LogContext.removeIPAddress();
        }
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.TOGGLE_MOVIE);

        String idParam = null;
        boolean newStatus;

        try {
            idParam = req.getParameter("id");
            int movieId = Integer.parseInt(idParam);
            newStatus = Boolean.parseBoolean(req.getParameter("active"));
            
            LogContext.setResource("Movie ID: " + movieId);

            Movie movie = new ToggleMovieStatusDAO(getConnection(), movieId, newStatus).access().getOutputParam();

            if (movie == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/movies?error=Movie+not+found");
            } else {
                String statusMsg = movie.getActive() ? "enabled" : "disabled";
                LOGGER.info("Successfully %s movie %s (ID: %d)", statusMsg, movie.getTitle(), movie.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/movies?success=Movie+status+updated");
            }

        } catch (NumberFormatException ex) {
            LOGGER.error("Invalid ID or status format during activation/deactivation", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/movies?error=Invalid+ID");
        } catch (SQLException ex) {
            LOGGER.error("Unexpected database error during movie activation/deactivation", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/movies?error=Unexpected+database+error");
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }
}