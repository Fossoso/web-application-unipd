package it.unipd.dei.webapp.servlet;

import java.io.IOException;
import java.sql.SQLException;

import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.UpdateAgeRatingDAO;
import it.unipd.dei.webapp.database.SearchAgeRatingByIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the modification of an existing age rating.
 */
public final class StaffEditAgeRatingServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());

        try {
            // Parse the ID from the URL parameter
            String idParam = req.getParameter("id");
            int ageRatingId = Integer.parseInt(idParam);

            // 2. Fetch the age rating from the database
            AgeRating ageRating = new SearchAgeRatingByIdDAO(getConnection(), ageRatingId).access().getOutputParam();

            if (ageRating == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Age+Rating+not+found");
                return;
            }

            // 3. Forward to the form with the pre-filled data
            req.setAttribute("ageRating", ageRating);
            req.getRequestDispatcher("/WEB-INF/views/edit-age-rating.jsp").forward(req, res);

        } catch (NumberFormatException e) {
            res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Invalid+Age+Rating+ID");
            return;
        } catch (SQLException ex) {
            LOGGER.error("Cannot retrieve the age rating for editing", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Database+error");
        } finally {
            LogContext.removeIPAddress();
        }
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.EDIT_AGE_RATING);

        // request parameters and models
        String idParam = null;
        String name = null;
        String description = null;
        boolean isRestricted = false;
		AgeRating ar = null;
		Message m = null;

        try {
            idParam = req.getParameter("id");
            int ageRatingId = Integer.parseInt(idParam);
            name = req.getParameter("name");
            name = (name != null) ? name.trim() : "";
            description = req.getParameter("description");
            description = (description != null) ? description.trim() : "";
            isRestricted = "true".equals(req.getParameter("isRestricted"));

            LogContext.setResource(name);

            ar = new AgeRating(ageRatingId, name, description, isRestricted);

            // Server-side validation
            m = validateInput(ar);

            if (m != null) {
                forwardWithError(req, res, ar, m);
                return;
            }

            // 2. Proceed with the update
            ar = new UpdateAgeRatingDAO(getConnection(), ar).access().getOutputParam();

            if (ar == null) {
                LOGGER.info("AgeRating object is null after DAO execution for: %s.", name);
                m = new Message("Cannot update the age rating: unknown error.", "E200", null);
                forwardWithError(req, res, ar, m);
            } else {
                LOGGER.info("Age rating %s (ID: %d) successfully updated", ar.getName(), ar.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?success=true");
            }
        } catch (NumberFormatException ex) {
            LOGGER.error("Invalid ID format during update attempt", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?error=Invalid+ID");
        } catch (SQLException ex) {
            // "23505" = Unique Violation
            if ("23505".equals(ex.getSQLState())) {
                m = new Message(String.format("Cannot update the age rating: %s already exists", name), "E300", ex.getMessage());
                LOGGER.error(new StringFormattedMessage("Cannot update the age rating: %s already exists ", name), ex);
            } else {
                m = new Message("Cannot update the age rating: unexpected error while accessing the database", "E200", ex.getMessage());
                LOGGER.error("Cannot update the age rating: unexpected error while accessing the database", ex);
            }

            forwardWithError(req, res, ar, m);
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }

    /**
     * Utility method for forwarding errors.
     * 
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param ar the AgeRating object.
     * @param m the message Object.
     * @throws ServletException if a server-side error occurs.
     * @throws IOException if any error occurs during client/server communication.
     */
    private void forwardWithError(HttpServletRequest req, HttpServletResponse res, AgeRating ar, Message m) throws ServletException, IOException {
        req.setAttribute("message", m);
        req.setAttribute("ageRating", ar);
        req.getRequestDispatcher("/WEB-INF/views/edit-age-rating.jsp").forward(req, res);
    }

  /**
   * Validates the inputs to prevent injection and ensure data integrity.
   * 
   * @param ar the object to validate.
   * @return a Message object containing the error, or null if valid.
   */
  private Message validateInput(AgeRating ar) {
    if (ar.getName().isEmpty()) {
      return new Message("Name missing.", "E400", null);
    }
    
    if (ar.getDescription().isEmpty()) {
      return new Message("Description missing.", "E400", null);
    }

    return null;
  }
}