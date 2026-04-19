package it.unipd.dei.webapp.servlet.agerating;

import java.io.IOException;
import java.sql.SQLException;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.agerating.DeleteAgeRatingDAO;
import it.unipd.dei.webapp.database.agerating.SearchAgeRatingByIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.movie.AgeRating;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the deletion of an age rating.
 */
public final class StaffDeleteAgeRatingServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());

        try {
            String idParam = req.getParameter("id");
            if (idParam == null || idParam.trim().isEmpty()) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Missing+Age+Rating+ID");
                return;
            }

            int ageRatingId = Integer.parseInt(idParam);

            // Fetch the age rating details
            AgeRating ageRating = new SearchAgeRatingByIdDAO(getConnection(), ageRatingId).access().getOutputParam();

            if (ageRating == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Age+Rating+not+found");
                return;
            }

            /*
                TO-DO: Check if deletion is possible
            */

            req.setAttribute("ageRating", ageRating);
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/age-ratings/delete-age-rating.jsp").forward(req, res);

        } catch (NumberFormatException e) {
            LOGGER.error("Error while loading age rating for deletion. Wrong format for the ID", e);
            res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Invalid+Age+Rating+ID");
        } catch (SQLException e) {
            LOGGER.error("Database error while loading age rating for deletion.", e);
            res.sendRedirect(req.getContextPath() + "/auth/age-ratings?error=Database+error");
        } finally {
            LogContext.removeIPAddress();
        }
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.DELETE_AGE_RATING);

        String idParam = null;
        Message m = null;

        try {
            idParam = req.getParameter("id");
            /* Missing check?? */
            int ageRatingId = Integer.parseInt(idParam);

            LogContext.setResource("Age Rating ID: " + ageRatingId);

            /*
                TO-DO: Check if deletion is possible
            */

            // Perform the deletion
            AgeRating deletedAgeRating = new DeleteAgeRatingDAO(getConnection(), ageRatingId).access().getOutputParam();

            if (deletedAgeRating == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Age+Rating+not+found+or+already+deleted");
            } else {
                LOGGER.info("Successfully deleted age rating %s (ID: %d)", deletedAgeRating.getName(), deletedAgeRating.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?success=Age+Rating+deleted");
            }

        } catch (NumberFormatException ex) {
            LOGGER.error("Invalid ID format during deletion attempt", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Invalid+ID");
        } catch (SQLException ex) {
            // "23503" = Foreign Key Violation (Fallback if the explicit check fails due to race conditions)
            if ("23503".equals(ex.getSQLState())) {
                LOGGER.error(new StringFormattedMessage("Foreign key violation: cannot delete age rating with ID %s", idParam), ex);
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Cannot+delete+age+rating+assigned+to+movies");
            } else {
                LOGGER.error("Unexpected database error during age rating deletion", ex);
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Unexpected+database+error");
            }
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }
}