package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.database.SearchMoviesByCategoryIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.Movie;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class CategoryServlet extends AbstractDatabaseServlet {


    /**
     * Handles the HTTP {@code GET} request.
     * <p>
     * Extracts the category ID from the URI path, retrieves the list of movies
     * associated with that category from the database, and forwards the data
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
        LogContext.setAction(Actions.SEARCH_MOVIES_BY_CATEGORY_ID);

        LOGGER.info("Accessing category page.");

        try {
            // Extract the extra path information after /auth/category
            String idParam = req.getParameter("id");

            // Handle invalid bare requests (e.g., "/auth/category" or "/auth/category/")
            if (idParam == null || idParam.trim().isEmpty()) {
                LOGGER.warn("No ID provided in the URL.");
                res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing person ID. Correct format: /auth/category?id={id}");
                return;
            }

            Integer categoryId;
            try {
                // Attempt to parse the ID into a Long object
                categoryId = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                LOGGER.warn("The provided ID is not a valid number: " + idParam);
                res.sendError(HttpServletResponse.SC_BAD_REQUEST, "The category ID must be a valid numeric format.");
                return;
            }

            // Execute the DAO to fetch the movies
            SearchMoviesByCategoryIdDAO dao = new SearchMoviesByCategoryIdDAO(getConnection(), categoryId);
            List<Movie> movies = dao.access().getOutputParam();
            LOGGER.info("Number of movies found: " + (movies != null ? movies.size() : "null"));

            // Bind the data to the request attributes and forward to the JSP
            req.setAttribute("movies", movies);
            req.setAttribute("categoryId", categoryId);
            req.setAttribute("categoryName", dao.getCategoryName());
            req.setAttribute("categoryDescription", dao.getCategoryDescription());

            req.getRequestDispatcher("/WEB-INF/views/category.jsp").forward(req, res);

        }
        catch (SQLException e) {
            LOGGER.error("Error retrieving the category movies.", e);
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