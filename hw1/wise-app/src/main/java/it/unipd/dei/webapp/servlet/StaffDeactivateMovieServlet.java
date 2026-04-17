package it.unipd.dei.webapp.servlet;

import java.io.IOException;
import java.sql.SQLException;

import it.unipd.dei.webapp.database.DeactivateMovieDAO;
import it.unipd.dei.webapp.database.SearchMovieByIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.Movie;
import it.unipd.dei.webapp.resource.MovieDetails;
import it.unipd.dei.webapp.resource.LogContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the deactivation of a movie in the system.
 */
public final class StaffDeactivateMovieServlet extends AbstractDatabaseServlet {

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
            MovieDetails movieDetails = new SearchMovieByIdDAO(getConnection(), movieId).access().getOutputParam();

            if (movieDetails == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/movies?error=Movie+not+found");
                return;
            }

            req.setAttribute("movie", movieDetails.getMovie());
            req.getRequestDispatcher("/WEB-INF/views/deactivate-movie.jsp").forward(req, res);

        } catch (NumberFormatException e) {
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
        LogContext.setAction(Actions.DEACTIVATE_MOVIE);

        String idParam = null;

        try {
            idParam = req.getParameter("id");
            int movieId = Integer.parseInt(idParam);
            LogContext.setResource("Movie ID: " + movieId);

            // Calls a DAO that sets 'is_active = false' rather than deleting the row
            Movie deactivatedMovie = new DeactivateMovieDAO(getConnection(), movieId).access().getOutputParam();

            if (deactivatedMovie == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/movies?error=Movie+not+found");
            } else {
                LOGGER.info("Successfully changed status for movie %s (ID: %d)", deactivatedMovie.getTitle(), deactivatedMovie.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/movies?success=Movie+status+updated");
            }

        } catch (NumberFormatException ex) {
            LOGGER.error("Invalid ID format during deactivation attempt", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/movies?error=Invalid+ID");
        } catch (SQLException ex) {
            LOGGER.error("Unexpected database error during movie deactivation", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/movies?error=Unexpected+database+error");
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }
}