package it.unipd.dei.webapp.servlet.genre;

import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import it.unipd.dei.webapp.utils.NameFormatter;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.genre.UpdateGenreDAO;
import it.unipd.dei.webapp.database.genre.SearchGenreByIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.movie.Genre;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the modification of an existing genre with strict sanitization.
 * Catching SQL state 23505 protects against renaming a genre to one that already exists.
 */
@WebServlet(name = "EditGenre", value = "/genres/edit-genre")
public final class StaffEditGenreServlet extends AbstractDatabaseServlet {

    /**
     * Regular expression to strictly validate genre names.
     */
    private static final String NAME_REGEX = "^[\\p{L}\\s\\-]{1,50}$";
    private static final Pattern NAME_PATTERN = Pattern.compile(NAME_REGEX);

    /**
     * Handles the HTTP GET request to display the edit form with pre-filled data.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @throws ServletException if a servlet-specific error occurs.
     * @throws IOException      if an I/O error occurs.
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
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/genres/edit-genre.jsp").forward(req, res);

        } catch (NumberFormatException e) {
            res.sendRedirect(req.getContextPath() + "/auth/staff/genres?error=Invalid+Genre+ID");
        } catch (SQLException ex) {
            LOGGER.error("Cannot retrieve the genre for editing", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/genres?error=Database+error");
        } finally {
            LogContext.removeIPAddress();
        }
    }

    /**
     * Handles the HTTP POST request to apply updates to a genre.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @throws ServletException if a servlet-specific error occurs.
     * @throws IOException      if an I/O error occurs.
     */
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.EDIT_GENRE);

        String idParam = null;
        String name = null;
        Genre genre = null;
        Message m = null;

        try {
            idParam = req.getParameter("id");
            int genreId = Integer.parseInt(idParam);

            name = req.getParameter("name");
            name = (name != null) ? NameFormatter.formatName(name) : "";

            LogContext.setResource(name + " (ID: " + genreId + ")");
            genre = new Genre(genreId, name);

            // Strict Server-side validation
            m = validateInput(genre);
            if (m != null) {
                forwardWithError(req, res, genre, m);
                return;
            }

            // Attempt update. Throws SQL 23505 if name already exists for another ID.
            genre = new UpdateGenreDAO(getConnection(), genre).access().getOutputParam();

            if (genre == null) {
                m = new Message("Cannot update the genre: unknown error or not found.", "E200", null);
                forwardWithError(req, res, genre, m);
            } else {
                LOGGER.info("Genre %s (ID: %d) successfully updated", genre.getName(), genre.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/genres?success=true");
            }
        } catch (NumberFormatException ex) {
            LOGGER.error("Invalid ID format during update attempt", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/genres?error=Invalid+ID");
        } catch (SQLException ex) {
            // "23505" = Unique Violation
            if ("23505".equals(ex.getSQLState())) {
                m = new Message(String.format("Cannot update: the genre '%s' already exists.", name), "E300", ex.getMessage());
                LOGGER.error(new StringFormattedMessage("Cannot update the genre: %s already exists ", name), ex);
            } else {
                m = new Message("Cannot update the genre: unexpected error while accessing the database", "E200", ex.getMessage());
                LOGGER.error("Cannot update the genre: unexpected error while accessing the database", ex);
            }
            forwardWithError(req, res, genre, m);
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }

    /**
     * Utility method for forwarding errors back to the edit form.
     *
     * @param req   the HTTP request.
     * @param res   the HTTP response.
     * @param genre the Genre object.
     * @param m     the message Object.
     * @throws ServletException if a server-side error occurs.
     * @throws IOException      if any error occurs during client/server communication.
     */
    private void forwardWithError(HttpServletRequest req, HttpServletResponse res, Genre genre, Message m) throws ServletException, IOException {
        req.setAttribute("message", m);
        req.setAttribute("genre", genre); // Preserve input
        req.getRequestDispatcher("/WEB-INF/views/auth/staff/genres/edit-genre.jsp").forward(req, res);
    }

    /**
     * Validates input fields to prevent injection.
     *
     * @param genre the object to validate.
     * @return a Message object containing the error, or null if valid.
     */
    private Message validateInput(Genre genre) {
        if (genre.getName() == null || genre.getName().isEmpty()) {
            return new Message("Name missing.", "E400", null);
        }

        if (!NAME_PATTERN.matcher(genre.getName()).matches()) {
            return new Message("Invalid genre name format. Only letters, spaces, and hyphens are allowed (max 50 characters).", "E400", null);
        }

        return null;
    }
}