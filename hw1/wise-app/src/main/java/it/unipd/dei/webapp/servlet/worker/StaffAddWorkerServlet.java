package it.unipd.dei.webapp.servlet.worker;

import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

import it.unipd.dei.webapp.database.worker.GetWorkerByNameSurnameDAO;
import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.worker.CreateWorkerDAO;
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
 * Creates a new worker (actor/director) in the database.
 */
@WebServlet(name = "AddWorker", value = "/workers/add-worker")
public final class StaffAddWorkerServlet extends AbstractDatabaseServlet {

    /**
     * Regular expression to strictly validate names and surnames.
     * Allows letters (including Unicode), spaces, hyphens, and apostrophes.
     */
    private static final String NAME_REGEX = "^[\\p{L}\\s\\-']{1,50}$";
    private static final Pattern NAME_PATTERN = Pattern.compile(NAME_REGEX);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        // LogContext.setAction(Actions.VIEW_CREATE_WORKER); // Optional: to track view actions

        try {
            // Forward to the JSP containing the form
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/workers/add-worker.jsp").forward(req, res);
        } finally {
            LogContext.removeIPAddress();
        }
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.CREATE_WORKER);

        String name = null;
        String surname = null;
        Worker worker = null;
        Message m = null;

        try {
            name = req.getParameter("name");
            name = (name != null) ? NameFormatter.formatName(name) : "";

            surname = req.getParameter("surname");
            surname = (surname != null) ? NameFormatter.formatName(surname) : "";

            // Track the resource being acted upon in the logs
            LogContext.setResource(name + " " + surname);

            worker = new Worker(name, surname);

            // Strict server-side validation
            m = validateInput(worker);

            if (m != null) {
                // Validation failed, send back to form with error message
                req.setAttribute("message", m);
                req.getRequestDispatcher("/WEB-INF/views/auth/staff/workers/add-worker.jsp").forward(req, res);
                return;
            }

            // 1. Check if the worker already exists using the provided DAO
            Worker existingWorker = new GetWorkerByNameSurnameDAO(getConnection(), name, surname).access().getOutputParam();

            if (existingWorker != null) {
                // The worker is already in the database
                m = new Message(String.format("Cannot create the worker: %s %s already exists", name, surname), "E300", null);
                LOGGER.warn("Attempted to add an already existing worker: %s %s", name, surname);

                req.setAttribute("message", m);
                req.getRequestDispatcher("/WEB-INF/views/auth/staff/workers/add-worker.jsp").forward(req, res);
                return; // Stop execution here
            }

            // 2. If the worker does not exist, proceed with the insertion
            worker = new CreateWorkerDAO(getConnection(), worker).access().getOutputParam();

            if (worker == null) {
                m = new Message("Cannot create the worker: unknown error.", "E200", null);
                req.setAttribute("message", m);
                req.getRequestDispatcher("/WEB-INF/views/auth/staff/workers/add-worker.jsp").forward(req, res);
            } else {
                LOGGER.info("Worker %s (ID: %d) successfully created in the database",
                        worker.getName() + " " + worker.getSurname(), worker.getId());

                // Success: Redirect to the workers management page
                res.sendRedirect(req.getContextPath() + "/auth/staff/workers?success=true");
            }

        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                m = new Message(String.format("Cannot create the worker: %s %s already exists", name, surname), "E300", ex.getMessage());
                LOGGER.error(new StringFormattedMessage("Cannot create the worker: %s %s already exists ", name, surname), ex);
            } else {
                m = new Message("Cannot create the worker: unexpected error while accessing the database", "E200", ex.getMessage());
                LOGGER.error("Cannot create the worker: unexpected error while accessing the database", ex);
            }

            // Forward back to form on error
            req.setAttribute("message", m);
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/workers/add-worker.jsp").forward(req, res);

        } finally {
            // Clean up context to prevent memory leaks in thread pool
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }

    /**
     * Validates the inputs to prevent injection and ensure data integrity.
     * * @param worker the worker object to validate
     *
     * @return a Message object containing the error, or null if valid.
     */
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