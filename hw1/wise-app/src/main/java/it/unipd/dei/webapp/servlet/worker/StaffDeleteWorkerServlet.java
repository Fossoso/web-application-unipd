package it.unipd.dei.webapp.servlet.worker;

import java.io.IOException;
import java.sql.SQLException;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.worker.DeleteWorkerDAO;
import it.unipd.dei.webapp.database.worker.SearchWorkerByIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.movie.Worker;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the deletion of a worker, ensuring proper confirmation and referential integrity checks.
 */
@WebServlet(name = "DeleteWorker", value = "/workers/delete-worker")
public final class StaffDeleteWorkerServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());

        try {
            String idParam = req.getParameter("id");
            if (idParam == null || idParam.trim().isEmpty()) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/workers?error=Missing+Worker+ID");
                return;
            }

            int workerId = Integer.parseInt(idParam);

            // Fetch the worker details to display on the confirmation page
            Worker worker = new SearchWorkerByIdDAO(getConnection(), workerId).access().getOutputParam();

            if (worker == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/workers?error=Worker+not+found");
                return;
            }

            req.setAttribute("worker", worker);
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/workers/delete-worker.jsp").forward(req, res);

        } catch (NumberFormatException e) {
            res.sendRedirect(req.getContextPath() + "/auth/staff/workers?error=Invalid+Worker+ID");
        } catch (SQLException ex) {
            LOGGER.error("Database error while loading worker for deletion.", ex);
            res.sendRedirect(req.getContextPath() + "/auth//workers?error=Database+error");
        } finally {
            LogContext.removeIPAddress();
        }
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.DELETE_WORKER);

        String idParam = null;
        Message m = null;

        try {
            idParam = req.getParameter("id");
            int workerId = Integer.parseInt(idParam);

            LogContext.setResource("Worker ID: " + workerId);

            // Perform the deletion
            Worker deletedWorker = new DeleteWorkerDAO(getConnection(), workerId).access().getOutputParam();

            if (deletedWorker == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/workers?error=Worker+not+found+or+already+deleted");
            } else {
                LOGGER.info("Successfully deleted worker %s %s (ID: %d)", deletedWorker.getName(), deletedWorker.getSurname(), deletedWorker.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/workers?success=Worker+deleted");
            }

        } catch (NumberFormatException ex) {
            LOGGER.error("Invalid ID format during deletion attempt", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/workers?error=Invalid+ID");
        } catch (SQLException ex) {
            // "23503" = Foreign Key Violation
            if ("23503".equals(ex.getSQLState())) {
                LOGGER.error(new StringFormattedMessage("Foreign key violation: cannot delete worker ID %s", idParam), ex);
                res.sendRedirect(req.getContextPath() + "/auth/staff/workers?error=Cannot+delete+worker+assigned+to+movies");
            } else {
                LOGGER.error("Unexpected database error during worker deletion", ex);
                res.sendRedirect(req.getContextPath() + "/auth/staff/workers?error=Unexpected+database+error");
            }
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }
}