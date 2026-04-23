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
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the deletion of an age rating.
 * @author Wise Team
 * @version 1.0
 * @since 1.0
 */
public final class StaffDeleteAgeRatingServlet extends AbstractDatabaseServlet {

    /**
     * Retrieves the age rating and displays the deletion confirmation prompt.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        LOGGER.info("Showing the confirmation window for deleting an age rating.");

        try {
            String idParam = req.getParameter("id");
            if (idParam == null || idParam.trim().isEmpty()) {
                LOGGER.error("Error while loading age rating for deletion. ID is missing.");
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Missing+Age+Rating+ID");
                return;
            }

            int ageRatingId = Integer.parseInt(idParam);

            AgeRating ageRating = new SearchAgeRatingByIdDAO(getConnection(), ageRatingId).access().getOutputParam();

            if (ageRating == null) {
                LOGGER.error("Age Rating with ID %d not found for deletion.", ageRatingId);
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Age+Rating+not+found");
                return;
            }

            req.setAttribute("ageRating", ageRating);
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/age-ratings/delete-age-rating.jsp").forward(req, res);

        } catch (NumberFormatException e) {
            LOGGER.error("Error while loading age rating for deletion. Wrong format for the ID.", e);
            res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Invalid+Age+Rating+ID");
        } catch (SQLException e) {
            LOGGER.error("Database error while loading age rating for deletion.", e);
            res.sendRedirect(req.getContextPath() + "/auth/age-ratings?error=Database+error");
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }

    /**
     * Processes the deletion request.
     */
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.DELETE_AGE_RATING);

        int ageRatingId = -1;
        AgeRating deletedAgeRating = null;

        try {
            String idParam = req.getParameter("id");
            if (idParam == null || idParam.trim().isEmpty()) {
                LOGGER.error("Age rating deletion failed: ID is missing.");
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Missing+Age+Rating+ID");
                return;
            }

            ageRatingId = Integer.parseInt(idParam);

            LogContext.setResource("Age Rating ID: " + ageRatingId);

            // Perform the deletion
            deletedAgeRating = new DeleteAgeRatingDAO(getConnection(), ageRatingId).access().getOutputParam();

            if (deletedAgeRating == null) {
                LOGGER.error("Deletion failed: age rating with ID %d not found.", ageRatingId);
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Age+Rating+not+found+or+already+deleted");
            } else {
                LOGGER.info("Successfully deleted age rating %s (ID: %d)", deletedAgeRating.getName(), deletedAgeRating.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?success=Age+Rating+deleted");
            }

        } catch (NumberFormatException e) {
            LOGGER.error("Age rating deletion failed: invalid ID format.", e);
            res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Invalid+Age+Rating+ID");
        } catch (SQLException e) {
            // "23503" = Foreign Key Violation
            if ("23503".equals(e.getSQLState())) {
                LOGGER.error(new StringFormattedMessage("Foreign key violation: cannot delete age rating with ID %d.", ageRatingId), e);
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Cannot+delete+age+rating+assigned+to+movies");
            } else {
                LOGGER.error("Unexpected database error while deleting age rating.", e);
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Unexpected+database+error");
            }
        } catch (Exception e) {
            LOGGER.error("Cannot delete the age rating: unexpected fatal error.", e);
            res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Unexpected+error");
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }
}