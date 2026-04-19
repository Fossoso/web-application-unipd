package it.unipd.dei.webapp.servlet.category;

import java.io.IOException;
import java.sql.SQLException;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.category.UpdateCategoryDAO;
import it.unipd.dei.webapp.database.category.SearchCategoryByIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.movie.Category;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the modification of an existing category.
 */
public final class StaffEditCategoryServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());

        try {
            // Parse the ID from the URL parameter
            int categoryId = Integer.parseInt(req.getParameter("id"));

            // 2. Fetch the category from the database
            Category category = new SearchCategoryByIdDAO(getConnection(), categoryId).access().getOutputParam();

            if (category == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/categories?error=Category+not+found");
                return;
            }

            // 3. Forward to the form with the pre-filled data
            req.setAttribute("category", category);
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/categories/edit-category.jsp").forward(req, res);
        } catch (NumberFormatException e) {
            res.sendRedirect(req.getContextPath() + "/auth/staff/categories?error=Invalid+Category+ID");
        } catch (SQLException ex) {
            LOGGER.error("Cannot retrieve the category for editing", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/categories?error=Database+error");
        } finally {
            LogContext.removeIPAddress();
        }
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.EDIT_CATEGORY);

        // request parameters and models
        int categoryId;
        String name = null;
        String description = null;
        Category cat = null;
        Message m = null;

        try {
            categoryId = Integer.parseInt(req.getParameter("id"));
            name = req.getParameter("name");
            name = (name != null) ? name.trim() : "";
            description = req.getParameter("description");
            description = (description != null) ? description.trim() : "";

            LogContext.setResource(name);

            cat = new Category(categoryId, name, description, null);

            // Server-side validation
            m = validateInput(cat);

            if (m != null) {
                forwardWithError(req, res, cat, m);
                return;
            }

            // 2. Proceed with the update
            cat = new UpdateCategoryDAO(getConnection(), cat).access().getOutputParam();

            if (cat == null) {
                LOGGER.info("Category object is null after DAO execution for: %s.", name);
                m = new Message("Cannot update the category: unknown error.", "E200", null);
                forwardWithError(req, res, cat, m);
            } else {
                LOGGER.info("Category %s (ID: %d) successfully updated", cat.getName(), cat.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/categories?success=true");
            }
        } catch (NumberFormatException ex) {
            LOGGER.error("Invalid ID format during update attempt", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/categories?error=Invalid+ID");
        } catch (SQLException ex) {
            // "23505" = Unique Violation
            if ("23505".equals(ex.getSQLState())) {
                m = new Message(String.format("Cannot update the category: %s already exists", name), "E300", ex.getMessage());
                LOGGER.error(new StringFormattedMessage("Cannot update the category: %s already exists ", name), ex);
            } else {
                m = new Message("Cannot update the category: unexpected error while accessing the database", "E200", ex.getMessage());
                LOGGER.error("Cannot update the category: unexpected error while accessing the database", ex);
            }

            forwardWithError(req, res, cat, m);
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
     * @param cat the Category object.
     * @param m   the message Object.
     * @throws ServletException if a server-side error occurs.
     * @throws IOException      if any error occurs during client/server communication.
     */
    private void forwardWithError(HttpServletRequest req, HttpServletResponse res, Category cat, Message m) throws ServletException, IOException {
        req.setAttribute("message", m);
        req.setAttribute("category", cat);
        req.getRequestDispatcher("/WEB-INF/views/auth/staff/categories/edit-category.jsp").forward(req, res);
    }

    /**
     * Validates the inputs to prevent injection and ensure data integrity.
     *
     * @param cat the object to validate.
     * @return a Message object containing the error, or null if valid.
     */
    private Message validateInput(Category cat) {
        if (cat.getName().isEmpty()) {
            return new Message("Name missing.", "E400", null);
        }

        if (cat.getDescription().isEmpty()) {
            return new Message("Description missing.", "E400", null);
        }

        return null;
    }
}