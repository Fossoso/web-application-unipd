package it.unipd.dei.webapp.servlet.genre;

import java.io.IOException;
import java.sql.SQLException;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.genre.DeleteGenreDAO;
import it.unipd.dei.webapp.database.genre.SearchGenreByIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.movie.Genre;
import it.unipd.dei.webapp.resource.LogContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the deletion of a genre.
 * If the genre is assigned to movies, the foreign key constraint (23503) will block it.
 */
@WebServlet(name = "DeleteGenre", value = "/genres/delete-genre")
public final class StaffDeleteGenreServlet extends AbstractDatabaseServlet {

    /**
     * Handles the HTTP GET request to display the deletion confirmation page.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());

        try {
            String idParam = req.getParameter("id");
            if (idParam == null || idParam.trim().isEmpty()) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/genres?error=Missing+Genre+ID");
                return;
            }

            int genreId = Integer.parseInt(idParam);
            Genre genre = new SearchGenreByIdDAO(getConnection(), genreId).access().getOutputParam();

            if (genre == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/genres?error=Genre+not+found");
                return;
            }

            req.setAttribute("genre", genre);
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/genres/delete-genre.jsp").forward(req, res);

        } catch (NumberFormatException e) {
            LOGGER.error("Error while loading genre for deletion. Wrong format for the ID", e);
            res.sendRedirect(req.getContextPath() + "/auth/staff/genres?error=Invalid+Genre+ID");
        } catch (SQLException e) {
            LOGGER.error("Database error while loading genre for deletion.", e);
            res.sendRedirect(req.getContextPath() + "/auth/staff/genres?error=Database+error");
        } finally {
            LogContext.removeIPAddress();
        }
    }

    /**
     * Handles the HTTP POST request to execute the deletion.
     */
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.DELETE_GENRE);

        String idParam = null;

        try {
            idParam = req.getParameter("id");
            int genreId = Integer.parseInt(idParam);
            LogContext.setResource("Genre ID: " + genreId);

            Genre deletedGenre = new DeleteGenreDAO(getConnection(), genreId).access().getOutputParam();

            if (deletedGenre == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/genres?error=Genre+not+found+or+already+deleted");
            } else {
                LOGGER.info("Successfully deleted genre %s (ID: %d)", deletedGenre.getName(), deletedGenre.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/genres?success=Genre+deleted");
            }

        } catch (NumberFormatException ex) {
            LOGGER.error("Invalid ID format during deletion attempt", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/genres?error=Invalid+ID");
        } catch (SQLException ex) {
            // "23503" = Foreign Key Violation
            // Triggered if the genre is currently linked to any movie via HasGenre
            if ("23503".equals(ex.getSQLState())) {
                LOGGER.error(new StringFormattedMessage("Foreign key violation: cannot delete genre with ID %s", idParam), ex);
                res.sendRedirect(req.getContextPath() + "/auth/staff/genres?error=Cannot+delete+genre+because+it+is+assigned+to+movies");
            } else {
                LOGGER.error("Unexpected database error during genre deletion", ex);
                res.sendRedirect(req.getContextPath() + "/auth/staff/genres?error=Unexpected+database+error");
            }
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }
}