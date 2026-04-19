package it.unipd.dei.webapp.servlet.worker;

import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.worker.SearchWorkerByIdDAO;
import it.unipd.dei.webapp.database.worker.GetWorkerByNameSurnameDAO;
import it.unipd.dei.webapp.database.worker.UpdateWorkerDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.movie.Worker;
import it.unipd.dei.webapp.utils.NameFormatter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the modification of an existing worker.
 */
@WebServlet(name = "EditWorker", value = "/workers/edit-worker")
public final class StaffEditWorkerServlet extends AbstractDatabaseServlet {

    private static final String NAME_REGEX = "^[\\p{L}\\s\\-']{1,50}$";
    private static final Pattern NAME_PATTERN = Pattern.compile(NAME_REGEX);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());

        try {
            // Parse the ID from the URL parameter
            String idParam = req.getParameter("id");
            if (idParam == null || idParam.trim().isEmpty()) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/workers?error=Missing+Worker+ID");
                return;
            }

            int workerId;
            try {
                workerId = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/workers?error=Invalid+Worker+ID");
                return;
            }

            // 2. Fetch the worker from the database
            Worker worker = new SearchWorkerByIdDAO(getConnection(), workerId).access().getOutputParam();

            if (worker == null) {
                res.sendRedirect(req.getContextPath() + "/auth/staff/workers?error=Worker+not+found");
                return;
            }

            // 3. Forward to the form with the pre-filled data
            req.setAttribute("worker", worker);
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/workers/edit-worker.jsp").forward(req, res);

        } catch (SQLException ex) {
            LOGGER.error("Cannot retrieve the worker for editing", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/workers?error=Database+error");
        } finally {
            LogContext.removeIPAddress();
        }
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.EDIT_WORKER);

        String idParam = null;
        String name = null;
        String surname = null;
        Worker worker = null;
        Message m = null;

        try {
            idParam = req.getParameter("id");
            int workerId = Integer.parseInt(idParam);

            name = req.getParameter("name");
            name = (name != null) ? NameFormatter.formatName(name) : "";

            surname = req.getParameter("surname");
            surname = (surname != null) ? NameFormatter.formatName(surname) : "";

            LogContext.setResource(name + " " + surname + " (ID: " + workerId + ")");

            worker = new Worker(workerId, name, surname);

            // Strict server-side validation
            m = validateInput(worker);

            if (m != null) {
                req.setAttribute("message", m);
                //req.setAttribute("worker", worker); // Preserve user input
                req.getRequestDispatcher("/WEB-INF/views/auth/staff/workers/edit-worker.jsp").forward(req, res);
                return;
            }

            // 1. Check for duplicates: does another worker already have this name/surname?
            Worker existingWorker = new GetWorkerByNameSurnameDAO(getConnection(), name, surname).access().getOutputParam();

            // Collision check: if a worker is found AND their ID is different from the one we are editing
            if (existingWorker != null && existingWorker.getId() != workerId) {
                m = new Message(String.format("Cannot update: the worker %s %s already exists.", name, surname), "E300", null);
                LOGGER.warn("Attempted to rename worker ID %d to an existing worker name: %s %s", workerId, name, surname);

                req.setAttribute("message", m);
                req.setAttribute("worker", worker); // Preserve user input
                req.getRequestDispatcher("/WEB-INF/views/auth/staff/workers/edit-worker.jsp").forward(req, res);
                return;
            }

            // 2. Proceed with the update
            worker = new UpdateWorkerDAO(getConnection(), worker).access().getOutputParam();

            if (worker == null) {
                m = new Message("Cannot update the worker: not found or unknown error.", "E200", null);
                req.setAttribute("message", m);
                req.setAttribute("worker", worker);
                req.getRequestDispatcher("/WEB-INF/views/auth/staff/workers/edit-worker.jsp").forward(req, res);
            } else {
                LOGGER.info("Worker %s (ID: %d) successfully updated", worker.getName() + " " + worker.getSurname(), worker.getId());
                res.sendRedirect(req.getContextPath() + "/auth/staff/workers?success=true");
            }

        } catch (NumberFormatException ex) {
            LOGGER.error("Invalid ID format during update attempt", ex);
            res.sendRedirect(req.getContextPath() + "/auth/staff/workers?error=Invalid+ID");
        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                m = new Message(String.format("Cannot update the worker: %s %s already exists", name, surname), "E300", ex.getMessage());
                LOGGER.error(new StringFormattedMessage("Cannot update the worker: %s %s already exists ", name, surname), ex);
            } else {
                m = new Message("Cannot update the worker: unexpected error while accessing the database", "E200", ex.getMessage());
                LOGGER.error("Cannot update the worker: unexpected error while accessing the database", ex);
            }

            req.setAttribute("message", m);
            req.setAttribute("worker", worker);
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/workers/edit-worker.jsp").forward(req, res);

        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }

    private Message validateInput(Worker worker) {
        if (worker.getName().isEmpty()) {
            return new Message("Name missing.", "E400", null);
        }

        if (worker.getSurname().isEmpty()) {
            return new Message("Surname missing.", "E400", null);
        }

        if (!NAME_PATTERN.matcher(worker.getName()).matches()) {
            return new Message("Invalid name format. Only letters, spaces, hyphens, and apostrophes are allowed.", "E400", null);
        }

        if (!NAME_PATTERN.matcher(worker.getSurname()).matches()) {
            return new Message("Invalid surname format. Only letters, spaces, hyphens, and apostrophes are allowed.", "E400", null);
        }

        return null;
    }
}