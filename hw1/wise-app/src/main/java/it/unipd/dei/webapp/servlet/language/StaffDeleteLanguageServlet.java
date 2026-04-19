package it.unipd.dei.webapp.servlet.language;

import java.io.IOException;
import java.sql.SQLException;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.language.DeleteLanguageDAO;
import it.unipd.dei.webapp.database.language.SearchLanguageByIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.movie.Language;
import it.unipd.dei.webapp.resource.LogContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the removal of a language from the system.
 */
@WebServlet(name = "DeleteLanguage", value = "/languages/delete-language")
public final class StaffDeleteLanguageServlet extends AbstractDatabaseServlet {

    /**
     * Retrives the language and displays the deletion confirmation prompt.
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
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/languages/delete-language.jsp").forward(req, res);

        } catch (NumberFormatException e) {
            res.sendRedirect(req.getContextPath() + "/auth/staff/languages?error=Invalid+Language+ID");
        } catch (SQLException e) {
            LOGGER.error("Database error while loading language for deletion.", e);
            res.sendRedirect(req.getContextPath() + "/auth/staff/languages?error=Database+error");
        } finally {
            LogContext.removeIPAddress();
        }
    }

    /**
     * Processes the deletion request.
     */
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.DELETE_LANGUAGE);

        String idParam = null;

        try {
            idParam = req.getParameter("id");
            int langId = Integer.parseInt(idParam);
            LogContext.setResource("Language ID: " + langId);

            Language deletedLang = new DeleteLanguageDAO(getConnection(), langId).access().getOutputParam();

            if (deletedLang == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/languages?error=Language+not+found+or+already+deleted");
            } else {
                LOGGER.info("Successfully deleted language %s (ID: %d)", deletedLang.getName(), deletedLang.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/languages?success=Language+deleted");
            }

        } catch (NumberFormatException ex) {
            LOGGER.error("Invalid ID format during deletion attempt", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/languages?error=Invalid+ID");
        } catch (SQLException ex) {
            // "23503" = Foreign Key Violation (Language is mapped to Audio or Subtitle)
            if ("23503".equals(ex.getSQLState())) {
                LOGGER.error(new StringFormattedMessage("Foreign key violation: cannot delete language ID %s", idParam), ex);
                res.sendRedirect(req.getContextPath() + "/auth/staff/languages?error=Cannot+delete+language+assigned+as+audio+or+subtitles+to+movies");
            } else {
                LOGGER.error("Unexpected database error during language deletion", ex);
                res.sendRedirect(req.getContextPath() + "/auth/staff/languages?error=Unexpected+database+error");
            }
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }
}