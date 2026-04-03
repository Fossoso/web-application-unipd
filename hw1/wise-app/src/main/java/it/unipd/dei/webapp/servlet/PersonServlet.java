package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.database.SearchMoviesByWorkerIdDAO;
import it.unipd.dei.webapp.resource.Movie;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.Actions;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet that handles the retrieval and display of a single worker's filmography.
 * <p>
 * This servlet is expected to be mapped to {@code /auth/person/*} in the {@code web.xml}
 * deployment descriptor. It extracts the worker's ID dynamically from the URL path information.
 * </p>
 */
public class PersonServlet extends AbstractDatabaseServlet {

    /**
     * Handles the HTTP {@code GET} request.
     * <p>
     * Extracts the worker ID from the URI path, retrieves the list of movies
     * associated with that worker from the database, and forwards the data
     * to the corresponding JSP view.
     * </p>
     *
     * @param req the {@code HttpServletRequest} object that contains the request the client made to the servlet.
     * @param res the {@code HttpServletResponse} object that contains the response the servlet returns to the client.
     * @throws ServletException if the request for the GET could not be handled.
     * @throws IOException if an input or output error occurs while the servlet is handling the GET request.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {

        // Set up the logging context with the specific action
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());
        LogContext.setAction(Actions.SEARCH_MOVIES_BY_WORKER_ID);

        LOGGER.info("Accessing person/worker profile.");

        try {
            // Extract the extra path information after /auth/person
            String pathInfo = req.getPathInfo();

            // Handle invalid bare requests (e.g., "/auth/person" or "/auth/person/")
            if (pathInfo == null || pathInfo.equals("/")) {
                LOGGER.warn("No ID provided in the URL.");
                res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing person ID. Correct format: /auth/person/{id}");
                return;
            }

            // Extract the ID by removing the leading slash
            String idString = pathInfo.substring(1);

            // Prevent URLs with extra sub-paths (e.g., "/auth/person/5/extra")
            if (idString.contains("/")) {
                LOGGER.warn("Invalid URL format containing extra slashes: " + pathInfo);
                res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid URL format.");
                return;
            }

            Long workerId;
            try {
                // Attempt to parse the ID into a Long object
                workerId = Long.parseLong(idString);
            } catch (NumberFormatException e) {
                LOGGER.warn("The provided ID is not a valid number: " + idString);
                res.sendError(HttpServletResponse.SC_BAD_REQUEST, "The person ID must be a valid numeric format.");
                return;
            }

            // Execute the DAO to fetch the movies
            SearchMoviesByWorkerIdDAO dao = new SearchMoviesByWorkerIdDAO(getConnection(), workerId);
            List<Movie> movies = dao.access().getOutputParam();

            // Bind the data to the request attributes and forward to the JSP
            req.setAttribute("movies", movies);
            req.setAttribute("workerId", workerId);
            req.setAttribute("workerName", dao.getWorkerName());
            req.setAttribute("workerSurname", dao.getWorkerSurname());

            req.getRequestDispatcher("/WEB-INF/views/person.jsp").forward(req, res);

        } catch (SQLException e) {
            LOGGER.error("Error retrieving the filmography for the worker.", e);
            req.setAttribute("message", new Message("Internal database access error.", "E500", e.getMessage()));

            // Optional: forward to a generic error page
            // req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, res);
        } finally {
            // Clean up the logging context to prevent memory leaks or incorrect logs in thread pooling
            LogContext.removeIPAddress();
            LogContext.removeResource();
            LogContext.removeAction();
        }
    }
}