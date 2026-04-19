package it.unipd.dei.webapp.servlet.worker;

import it.unipd.dei.webapp.database.worker.GetAllWorkersDAO;
import it.unipd.dei.webapp.resource.movie.Worker;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Manages the retrieval and display of workers (actors, directors).
 * Access is restricted to staff and administrators to manage the movie industry personnel database.
 */
public class StaffWorkersServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {

        // Set context for logging purposes
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        try {
            // 1. Process potential alerts from previous redirects (PRG pattern)
            String errorParam = req.getParameter("error");
            if (errorParam != null && !errorParam.trim().isEmpty()) {
                // If there's an error in the URL, attach it as a standard Message resource
                req.setAttribute("message", new Message(errorParam, "E400", null));
            }

            String successParam = req.getParameter("success");
            if (successParam != null && !successParam.trim().isEmpty()) {
                // If the param is literally just "true" from an older implementation, translate it
                if ("true".equals(successParam)) {
                    successParam = "Operation completed successfully.";
                }
                // Pass the custom success string to the JSP
                req.setAttribute("message", new Message(successParam));
            }

            // 2. Database Access: Fetch the list of all workers using the DAO
            List<Worker> workers = new GetAllWorkersDAO(getConnection()).access().getOutputParam();

            // 3. Forward to the JSP view
            req.setAttribute("workers", workers);
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/workers/workers.jsp").forward(req, res);

        } catch (SQLException e) {
            LOGGER.error("Unable to fetch workers from the database.", e);
            req.setAttribute("message", new Message("An error occurred while accessing the database.", "E500", e.getMessage()));
            // Forwarding to the same JSP so the user still sees the UI skeleton instead of a blank 500 page
            req.getRequestDispatcher("/WEB-INF/views/auth/staff/workers/workers.jsp").forward(req, res);

        } catch (Exception e) {
            LOGGER.error("Unexpected error occurred retrieving workers.", e);
            res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }
}