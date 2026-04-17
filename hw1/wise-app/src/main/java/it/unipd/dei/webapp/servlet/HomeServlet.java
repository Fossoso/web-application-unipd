package it.unipd.dei.webapp.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.GetTrendingMoviesDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.authentication.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.Movie;
import it.unipd.dei.webapp.utils.JWTUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Retrieves trending movies.
 */
@WebServlet(name = "Home", value = "/home")
public final class HomeServlet extends AbstractDatabaseServlet {

    /**
     * Retrieves trending movies.
     *
     * @param req the HTTP request from the client.
     * @param res the HTTP response from the server.
     * @throws ServletException if a server-side error occurs.
     * @throws IOException      if any error occurs during client/server communication.
     */
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        // check if the user is already logged in: if so, I don't want him to see the welcome page
        AppUser loggedUser = JWTUtils.getUserFromCookies(req);

        if (loggedUser != null) {
            res.sendRedirect(req.getContextPath() + "/auth/catalog");
            return;
        }

        // setup logging
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.GET_TRENDING_MOVIES);

        // models
        List<Movie> movies = null;
        Message m = null;

        // business logic and database access
        try {
            // perform the operation on the database
            movies = new GetTrendingMoviesDAO(getConnection(), 10).access().getOutputParam();

            m = new Message("Trending movies successfully retrieved.");

            LOGGER.info("%d trending movies successfully retrieved", movies.size());
        } catch (SQLException ex) {
            // "E200" = generic system/database error
            m = new Message("Cannot extract trending movies: unexpected error while accessing the database", "E200",
                    ex.getMessage());

            LOGGER.error("Cannot extract trending movies: unexpected error while accessing the database", ex);
        }

        try {
            req.setAttribute("movies", movies);
            req.setAttribute("message", m);

            req.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(req, res);
        } catch (Exception ex) {
            // critical error
            LOGGER.error(new StringFormattedMessage("Unable to send response when retrieving trending movies"), ex);
            throw ex;
        } finally {
            // final cleaning
            LogContext.removeIPAddress();
            LogContext.removeAction();
        }
    }
}
