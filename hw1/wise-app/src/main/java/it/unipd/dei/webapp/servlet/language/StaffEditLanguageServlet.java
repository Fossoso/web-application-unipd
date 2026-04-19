package it.unipd.dei.webapp.servlet.language;

import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import it.unipd.dei.webapp.utils.NameFormatter;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.language.UpdateLanguageDAO;
import it.unipd.dei.webapp.database.language.SearchLanguageByIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.movie.Language;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the modification of a language with strict input validation.
 */
@WebServlet(name = "EditLanguage", value = "/languages/edit-language")
public final class StaffEditLanguageServlet extends AbstractDatabaseServlet {

    /**
     * Regular expression to strictly validate language names.
     */
    private static final String NAME_REGEX = "^[\\p{L}\\s\\-]{1,50}$";
    private static final Pattern NAME_PATTERN = Pattern.compile(NAME_REGEX);

    /**
     * Populates and renders the editing form.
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
                res.sendRedirect(req.getContextPath() + "/auth/staff/languages?error=Missing+Language+ID");
                return;
            }

            int langId = Integer.parseInt(idParam);
            Language language = new SearchLanguageByIdDAO(getConnection(), langId).access().getOutputParam();

            if (language == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/languages?error=Language+not+found");
                return;
            }

            req.setAttribute("language", language);
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/languages/edit-language.jsp").forward(req, res);

        } catch (NumberFormatException e) {
            res.sendRedirect(req.getContextPath() + "/auth/staff/languages?error=Invalid+Language+ID");
        } catch (SQLException ex) {
            LOGGER.error("Cannot retrieve the language for editing", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/languages?error=Database+error");
        } finally {
            LogContext.removeIPAddress();
        }
    }

    /**
     * Persists the changes to the database.
     * Relies on state 23505 to prevent renaming to an existing language.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @throws ServletException if a servlet-specific error occurs.
     * @throws IOException      if an I/O error occurs.
     */
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.EDIT_LANGUAGE);

        String idParam = null;
        String name = null;
        Language language = null;
        Message m = null;

        try {
            idParam = req.getParameter("id");
            int langId = Integer.parseInt(idParam);

            name = req.getParameter("name");
            name = (name != null) ? NameFormatter.formatName(name) : "";

            LogContext.setResource(name + " (ID: " + langId + ")");
            language = new Language(langId, name);

            // Strict Server-side validation
            m = validateInput(language);
            if (m != null) {
                forwardWithError(req, res, language, m);
                return;
            }

            language = new UpdateLanguageDAO(getConnection(), language).access().getOutputParam();

            if (language == null) {
                m = new Message("Cannot update language: not found or unknown error.", "E200", null);
                forwardWithError(req, res, language, m);
            } else {
                LOGGER.info("Language %s (ID: %d) successfully updated", language.getName(), language.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/languages?success=true");
            }
        } catch (NumberFormatException ex) {
            LOGGER.error("Invalid ID format during language update attempt", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/languages?error=Invalid+ID");
        } catch (SQLException ex) {
            // Unique Violation ensures we don't accidentally create duplicate names
            if ("23505".equals(ex.getSQLState())) {
                m = new Message(String.format("Cannot update: the language '%s' already exists.", name), "E300", ex.getMessage());
                LOGGER.error(new StringFormattedMessage("Cannot update language: %s already exists", name), ex);
            } else {
                m = new Message("Cannot update language due to a database error", "E200", ex.getMessage());
                LOGGER.error("Cannot update language: unexpected error while accessing the database", ex);
            }
            forwardWithError(req, res, language, m);
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }

    /**
     * Utility method for forwarding errors back to the edit form.
     *
     * @param req      the HTTP request.
     * @param res      the HTTP response.
     * @param language the Language object.
     * @param m        the message Object.
     * @throws ServletException if a server-side error occurs.
     * @throws IOException      if any error occurs during client/server communication.
     */
    private void forwardWithError(HttpServletRequest req, HttpServletResponse res, Language language, Message m) throws ServletException, IOException {
        req.setAttribute("message", m);
        req.setAttribute("language", language);
        req.getRequestDispatcher("/WEB-INF/views/auth/staff/languages/edit-language.jsp").forward(req, res);
    }

    /**
     * Validates input fields to prevent injection.
     *
     * @param language the object to validate.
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