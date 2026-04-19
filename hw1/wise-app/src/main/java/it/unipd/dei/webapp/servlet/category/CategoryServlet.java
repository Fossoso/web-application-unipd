package it.unipd.dei.webapp.servlet.category;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.movie.SearchMoviesByCategoryIdDAO;
import it.unipd.dei.webapp.database.category.SearchCategoryByIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.movie.Movie;
import it.unipd.dei.webapp.resource.movie.Category;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Searches for a category and associated movies by the category ID.
 */
@WebServlet(name = "CategoryServlet", value = "/category")
public final class CategoryServlet extends AbstractDatabaseServlet {

    /**
     * Searches for movies and category details by the category's ID.
     * * @param req the HTTP request from the client.
     *
     * @param res the HTTP response from the server.
     * @throws ServletException if a server-side error occurs.
     * @throws IOException      if any error occurs during client/server communication.
     */
    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        // setup logging
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.SEARCH_MOVIES_BY_CATEGORY_ID);

        // request parameters and models
        Integer categoryId = null;
        Category category = null;
        List<Movie> movies = null;
        Message m = null;

        // business logic and database access
        try {
            // retrieves the request parameter
            categoryId = Integer.parseInt(req.getParameter("id"));

            /// perform the operation on the database
            category = new SearchCategoryByIdDAO(getConnection(), categoryId).access().getOutputParam();

            if (category == null) {
                m = new Message("The requested category is not available.", "E404", null);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                LOGGER.info("The category with ID %d is not avialable.", categoryId);
            } else {
                // if category exists, fetch the filmography
                movies = new SearchMoviesByCategoryIdDAO(getConnection(), categoryId).access().getOutputParam();

                m = new Message("Category profile and filmography successfully retrieved.");

                LOGGER.info("Category and movies successfully searched by ID %d.", categoryId);
            }
        } catch (NumberFormatException ex) {
            // "E100" = validation error
            m = new Message("Cannot search for a category. Invalid category ID. Please provide a valid integer number", "E100", ex.getMessage());

            LOGGER.error(
                    new StringFormattedMessage("Cannot search for a category. The category ID %s is invalid: it must be an integer", req.getParameter("id")), ex);
        } catch (SQLException ex) {
            // "E200" = generic system/database error
            m = new Message("Cannot search for a category: unexpected error while accessing the database", "E200",
                    ex.getMessage());

            LOGGER.error("Cannot search for a category: unexpected error while accessing the database", ex);
        }

        try {
            req.setAttribute("category", category);
            req.setAttribute("movies", movies);
            req.setAttribute("message", m);

            req.getRequestDispatcher("/WEB-INF/views/auth/browse/category.jsp").forward(req, res);
        } catch (Exception ex) {
            // critical error
            LOGGER.error(new StringFormattedMessage("Unable to send response when searching for a category by ID %d", categoryId), ex);
            throw ex;
        } finally {
            // final cleaning
            LogContext.removeIPAddress();
            LogContext.removeAction();
        }
    }
}