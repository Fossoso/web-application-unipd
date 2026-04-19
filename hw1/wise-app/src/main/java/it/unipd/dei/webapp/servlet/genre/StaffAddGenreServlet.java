package it.unipd.dei.webapp.servlet.genre;

import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import it.unipd.dei.webapp.utils.NameFormatter;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.rentals.CreateGenreDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.movie.Genre;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Creates a new genre in the database with strict input sanitization.
 * Relies on database constraints to prevent duplicate entries.
 */
@WebServlet(name = "AddGenre", value = "/genres/add-genre")
public final class StaffAddGenreServlet extends AbstractDatabaseServlet {

    /**
     * Regular expression to strictly validate genre names.
     * Allows letters (including Unicode), spaces, and hyphens up to 50 characters.
     * Prevents script injection and invalid characters.
     */
    private static final String NAME_REGEX = "^[\\p{L}\\s\\-]{1,50}$";
    private static final Pattern NAME_PATTERN = Pattern.compile(NAME_REGEX);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            // Forward to the JSP containing the form
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/genres/add-genre.jsp").forward(req, res);
        } finally {
            LogContext.removeIPAddress();
        }
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.CREATE_GENRE);

        String name = null;
        Genre genre = null;
        Message m = null;

        try {
            name = req.getParameter("name");
            name = (name != null) ? NameFormatter.formatName(name) : "";

            LogContext.setResource(name);
            genre = new Genre(name);

            // Strict Server-side validation
            m = validateInput(genre);

            if (m != null) {
                forwardWithError(req, res, m);
                return;
            }

            // Attempt database insertion. Will throw SQLException state 23505 if name exists.
            genre = new CreateGenreDAO(getConnection(), genre).access().getOutputParam();

            if (genre == null) {
                LOGGER.info("Genre object is null after DAO execution for: %s.", name);
                m = new Message("Cannot create the genre: unknown error.", "E200", null);
                forwardWithError(req, res, m);
            } else {
                LOGGER.info("Genre %s (ID: %d) created successfully in the database", genre.getName(), genre.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/genres?success=true");
            }
        } catch (SQLException ex) {
            // "23505" = Unique Violation (Duplicate name)
            if ("23505".equals(ex.getSQLState())) {
                m = new Message(String.format("Cannot create the genre: '%s' already exists.", name), "E300", ex.getMessage());
                LOGGER.error(new StringFormattedMessage("Cannot create the genre: %s already exists ", name), ex);
            } else {
                m = new Message("Cannot create the genre: unexpected error while accessing the database", "E200", ex.getMessage());
                LOGGER.error("Cannot create the genre: unexpected error while accessing the database", ex);
            }
            forwardWithError(req, res, m);
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }

    /**
     * Utility method for forwarding errors back to the form.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param m   the message Object.
     * @throws ServletException if a server-side error occurs.
     * @throws IOException      if any error occurs during client/server communication.
     */
    private void forwardWithError(HttpServletRequest req, HttpServletResponse res, Message m) throws ServletException, IOException {
        req.setAttribute("message", m);
        req.getRequestDispatcher("/WEB-INF/views/auth/staff/genres/add-genre.jsp").forward(req, res);
    }

    /**
     * Validates the genre inputs to prevent injection and ensure data integrity.
     * * @param genre the object to validate.
     *
     * @return a Message object containing the error, or null if valid.
     */
    private Message validateInput(Genre genre) {
        if (genre.getName() == null || genre.getName().isEmpty()) {
            return new Message("Name missing. Please provide a genre name.", "E400", null);
        }

        if (!NAME_PATTERN.matcher(genre.getName()).matches()) {
            return new Message("Invalid genre name format. Only letters, spaces, and hyphens are allowed (max 50 characters).", "E400", null);
        }

        return null;
    }
}