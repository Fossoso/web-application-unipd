package it.unipd.dei.webapp.servlet.catalog;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.movie.GetCategoriesWithMoviesDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.movie.CategoryWithMovies;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Retrieves a movie catalog.
 */
@WebServlet(name = "MovieCatalog", value = "/catalog")
public final class MovieCatalogServlet extends AbstractDatabaseServlet {

    /**
     * Retrieves a movie catalog.
     *
     * @param req the HTTP request from the client.
     * @param res the HTTP response from the server.
     * @throws ServletException if a server-side error occurs.
     * @throws IOException      if any error occurs during client/server communication.
     */
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        // setup logging
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.GET_MOVIE_CATALOG);

        // models
        List<CategoryWithMovies> collections = null;
        Message m = null;

        // business logic and database access
        try {
            // perform the operation on the database
            collections = new GetCategoriesWithMoviesDAO(getConnection(), 20, 30).access().getOutputParam();

            m = new Message("Movie catalog successfully retrieved.");

            LOGGER.info("Movie catalog successfully retrieved");
        } catch (SQLException ex) {
            // "E200" = generic system/database error
            m = new Message("Cannot retrieve a movie catalog: unexpected error while accessing the database", "E200",
                    ex.getMessage());

            LOGGER.error("Cannot retrieve a movie catalog: unexpected error while accessing the database", ex);
        }

        try {
            req.setAttribute("collections", collections);
            req.setAttribute("message", m);

            req.getRequestDispatcher("/WEB-INF/views/auth/browse/movie-catalog-result.jsp").forward(req, res);
        } catch (Exception ex) {
            // critical error
            LOGGER.error(new StringFormattedMessage("Unable to send response when retrieving a movie catalog"), ex);
            throw ex;
        } finally {
            // final cleaning
            LogContext.removeIPAddress();
            LogContext.removeAction();
        }
    }
}
