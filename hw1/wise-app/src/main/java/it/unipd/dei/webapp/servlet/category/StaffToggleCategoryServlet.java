package it.unipd.dei.webapp.servlet.category;

import java.io.IOException;
import java.sql.SQLException;

import it.unipd.dei.webapp.database.category.SearchCategoryByIdDAO;
import it.unipd.dei.webapp.database.category.ToggleCategoryStatusDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.movie.Category;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Toggle a category in the system.
 */
public final class StaffToggleCategoryServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());

        try {
            int categoryId = Integer.parseInt(req.getParameter("id"));

            Category category = new SearchCategoryByIdDAO(getConnection(), categoryId).access().getOutputParam();

            if (category == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/categories?error=Category+not+found");
                return;
            }

            req.setAttribute("category", category);
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/categories/toggle-category.jsp").forward(req, res);

        } catch (NumberFormatException e) {
            LOGGER.error("Error while loading category for activation/deactivation. Invalid ID.");
            res.sendRedirect(req.getContextPath() + "/auth/staff/categories?error=Invalid+Category+ID");
        } catch (SQLException e) {
            LOGGER.error("Database error while loading category for activation/deactivation.", e);
            res.sendRedirect(req.getContextPath() + "/auth/staff/categories?error=Database+error");
        } finally {
            LogContext.removeIPAddress();
        }
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.TOGGLE_CATEGORY);

        int categoryId;
        boolean newStatus;

        try {
            categoryId = Integer.parseInt(req.getParameter("id"));
            newStatus = Boolean.parseBoolean(req.getParameter("active"));

            LogContext.setResource("Category ID: " + categoryId);

            Category category = new ToggleCategoryStatusDAO(getConnection(), categoryId, newStatus).access().getOutputParam();

            if (category == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/categories?error=Category+not+found");
            } else {
                String statusMsg = category.getActive() ? "enabled" : "disabled";
                LOGGER.info("Successfully %s category %s (ID: %d)", statusMsg, category.getName(), category.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/categories?success=Category+status+updated");
            }
        } catch (NumberFormatException ex) {
            LOGGER.error("Invalid ID or status format during activation/deactivation", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/categories?error=Invalid+Parameters");
        } catch (SQLException ex) {
            LOGGER.error("Unexpected database error during category activation/deactivation", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/categories?error=Unexpected+database+error");
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }
}