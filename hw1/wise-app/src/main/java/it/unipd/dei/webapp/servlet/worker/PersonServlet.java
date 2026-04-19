package it.unipd.dei.webapp.servlet.worker;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.movie.SearchMoviesByWorkerIdDAO;
import it.unipd.dei.webapp.database.worker.SearchWorkerByIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.movie.Movie;
import it.unipd.dei.webapp.resource.movie.Worker;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Searches for a worker and their associated filmography by the worker's ID.
 */
@WebServlet(name = "PersonServlet", value = "/person")
public final class PersonServlet extends AbstractDatabaseServlet {

    /**
     * Searches for a worker and their associated filmography by the worker's ID.
     * * @param req the HTTP request from the client.
     *
     * @param res the HTTP response from the server.
     *            * @throws ServletException if a server-side error occurs.
     * @throws IOException if any error occurs during client/server communication.
     */
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        // setup logging
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.SEARCH_MOVIES_BY_WORKER_ID);

        // request parameters and models
        Integer workerId = null;
        Worker worker = null;
        List<Movie> movies = null;
        Message m = null;

        // business logic and database access
        try {
            // retrieves the request parameter
            workerId = Integer.parseInt(req.getParameter("id"));

            // perform the operation on the database
            worker = new SearchWorkerByIdDAO(getConnection(), workerId).access().getOutputParam();

            if (worker == null) {
                m = new Message("Nothing retrieved. The ID is not associated with any worker.");

                LOGGER.info("Nothing retrieved. There is no worker with ID %d", workerId);
            } else {
                // if worker exists, fetch the filmography
                movies = new SearchMoviesByWorkerIdDAO(getConnection(), workerId).access().getOutputParam();

                m = new Message("Worker profile and filmography successfully retrieved.");

                LOGGER.info("Worker and movies successfully searched by ID %d.", workerId);
            }
        } catch (NumberFormatException ex) {
            // "E100" = validation error
            m = new Message("Cannot search for a worker. Invalid worker ID.", "E100", ex.getMessage());

            LOGGER.error(
                    new StringFormattedMessage("Cannot search for a worker. The worker ID %s is invalid: it must be an integer", req.getParameter("id")), ex);
        } catch (SQLException ex) {
            // "E200" = generic system/database error
            m = new Message("Cannot search for a worker: unexpected error while accessing the database", "E200",
                    ex.getMessage());

            LOGGER.error("Cannot search for a worker: unexpected error while accessing the database", ex);
        }

        try {
            req.setAttribute("worker", worker);
            req.setAttribute("movies", movies);
            req.setAttribute("message", m);

            req.getRequestDispatcher("/WEB-INF/views/auth/browse/person.jsp").forward(req, res);
        } catch (Exception ex) {
            // critical error
            LOGGER.error(new StringFormattedMessage("Unable to send response when searching for a worker by ID %d", workerId), ex);
            throw ex;
        } finally {
            // final cleaning
            LogContext.removeIPAddress();
            LogContext.removeAction();
        }
    }
}