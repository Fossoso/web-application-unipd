package it.unipd.dei.webapp.servlet.language;

import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import it.unipd.dei.webapp.utils.NameFormatter;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.language.CreateLanguageDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.movie.Language;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Creates a new language in the database with strict input validation.
 */
@WebServlet(name = "AddLanguage", value = "/languages/add-language")
public final class StaffAddLanguageServlet extends AbstractDatabaseServlet {

    /**
     * Regular expression to strictly validate language names.
     * Allows letters (including Unicode) and spaces up to 50 characters.
     */
    private static final String NAME_REGEX = "^[\\p{L}\\s\\-]{1,50}$";
    private static final Pattern NAME_PATTERN = Pattern.compile(NAME_REGEX);

    /**
     * Forwards to the language creation view.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @throws ServletException if a servlet-specific error occurs.
     * @throws IOException      if an I/O error occurs.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/auth/staff/languages/add-language.jsp").forward(req, res);
    }

    /**
     * Submits the new language to the database safely.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @throws ServletException if a servlet-specific error occurs.
     * @throws IOException      if an I/O error occurs.
     */
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.CREATE_LANGUAGE);

        String name = null;
        Language language = null;
        Message m = null;

        try {
            name = req.getParameter("name");
            name = (name != null) ? NameFormatter.formatName(name) : "";

            LogContext.setResource(name);
            language = new Language(name);

            // Strict Server-side validation
            m = validateInput(language);
            if (m != null) {
                forwardWithError(req, res, m);
                return;
            }

            // Database insertion
            language = new CreateLanguageDAO(getConnection(), language).access().getOutputParam();

            if (language == null) {
                LOGGER.info("Language object is null after DAO execution for: %s.", name);
                m = new Message("Cannot create the language: unknown error.", "E200", null);
                forwardWithError(req, res, m);
            } else {
                LOGGER.info("Language %s (ID: %d) created successfully", language.getName(), language.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/languages?success=true");
            }
        } catch (SQLException ex) {
            // "23505" = Unique Violation
            if ("23505".equals(ex.getSQLState())) {
                m = new Message(String.format("Cannot create language: '%s' already exists", name), "E300", ex.getMessage());
                LOGGER.error(new StringFormattedMessage("Cannot create language: %s already exists ", name), ex);
            } else {
                m = new Message("Cannot create the language: unexpected database error", "E200", ex.getMessage());
                LOGGER.error("Cannot create the language: unexpected error while accessing the database", ex);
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
        req.getRequestDispatcher("/WEB-INF/views/auth/staff/languages/add-language.jsp").forward(req, res);
    }

    /**
     * Validates the inputs to prevent injection and ensure data integrity.
     * * @param language the object to validate.
     *
     * @return a Message object containing the error, or null if valid.
     */
    private Message validateInput(Language language) {
        if (language.getName() == null || language.getName().isEmpty()) {
            return new Message("Language name cannot be empty.", "E400", null);
        }

        if (!NAME_PATTERN.matcher(language.getName()).matches()) {
            return new Message("Invalid language name format. Only letters, spaces, and hyphens are allowed (max 50 characters).", "E400", null);
        }

        return null;
    }
}