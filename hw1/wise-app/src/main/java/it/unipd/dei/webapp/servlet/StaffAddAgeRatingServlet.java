package it.unipd.dei.webapp.servlet;

import java.io.IOException;
import java.sql.SQLException;

import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.CreateAgeRatingDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Creates a new age rating in the database.
 */
public final class StaffAddAgeRatingServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/add-age-rating.jsp").forward(req, res);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.CREATE_AGE_RATING);

        // request parameters and models
        String name = null;
        String description = null;
        int age;
        AgeRating ar = null;
        Message m = null;

        try {
            name = req.getParameter("name");
            name = (name != null) ? name.trim() : "";
            description = req.getParameter("description");
            description = (description != null) ? description.trim() : "";
            age = Integer.parseInt(req.getParameter("age"));

            LogContext.setResource(name);

            ar = new AgeRating(name, description, age);

            // Server-side validation
            m = validateInput(ar);

            if (m != null) {
                forwardWithError(req, res, m);
                return;
            }

            ar = new CreateAgeRatingDAO(getConnection(), ar).access().getOutputParam();

            if (ar == null) {
                LOGGER.info("AgeRating object is null after DAO execution for: %s.", name);
                m = new Message("Cannot create the age rating: unknown error.", "E200", null);
                forwardWithError(req, res, m);
            } else {
                LOGGER.info("Age rating %s (ID: %d) created successfully in the database", ar.getName(), ar.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/age-ratings?success=true");
            }
        } catch (NumberFormatException ex) {
            LOGGER.error("Cannot create the age rating: wrong number format(s)", ex);
            m = new Message("Cannot create the age rating: wrong number format(s).", "E400", ex.getMessage());
            forwardWithError(req, res, m);
        } catch (SQLException ex) {
            // "23505" = Unique Violation
            if ("23505".equals(ex.getSQLState())) {
                // "E300" = business error
                m = new Message(String.format("Cannot create the age rating: %s already exists", name), "E300",
                        ex.getMessage());

                LOGGER.error(
                        new StringFormattedMessage("Cannot create the age rating: %s already exists ", name),
                        ex);
            } else {
                // "E200" = generic system/database error
                m = new Message("Cannot create the age rating: unexpected error while accessing the database", "E200",
                        ex.getMessage());

                LOGGER.error("Cannot create the age rating: unexpected error while accessing the database", ex);
            }

            forwardWithError(req, res, m);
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
     * @param m   the message Object.
     * @throws ServletException if a server-side error occurs.
     * @throws IOException      if any error occurs during client/server communication.
     */
    private void forwardWithError(HttpServletRequest req, HttpServletResponse res, Message m) throws ServletException, IOException {
        req.setAttribute("message", m);
        req.getRequestDispatcher("/WEB-INF/views/add-age-rating.jsp").forward(req, res);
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

        if (ar.getAge() < 0 || ar.getAge() > 18) {
            return new Message("Age must be between 0 and 18.", "E400", null);
        }

        return null;
    }
}
