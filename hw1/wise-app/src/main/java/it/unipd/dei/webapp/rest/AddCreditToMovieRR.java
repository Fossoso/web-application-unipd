package it.unipd.dei.webapp.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

import it.unipd.dei.webapp.database.AddCreditToMovieDAO;
import it.unipd.dei.webapp.database.AddGenreToMovieDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.Credit;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource to add a credit to a movie.
 */
public class AddCreditToMovieRR extends AbstractRR {

    /**
     * Creates a new REST resource to add a credit to a movie.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the database connection.
     */
    public AddCreditToMovieRR(final HttpServletRequest req, final HttpServletResponse res, Connection con) {
        super(Actions.ADD_CREDIT_TO_MOVIE, req, res, con);
    }

    @Override
    protected void doServe() throws IOException {
        Message m = null;
        Credit credit = null;

        try {
            // extracts "REST parameters" (e.g., {id} in movie/{id})
            @SuppressWarnings("unchecked") final Map<String, String> restParameters = (Map<String, String>) req.getAttribute("restParameters");
            final int movieId = Integer.parseInt(restParameters.get("param1"));
            final int workerId = Integer.parseInt(restParameters.get("param2"));
            final int roleId = Integer.parseInt(restParameters.get("param3"));

            LogContext.setResource(movieId + ":" + workerId + ":" + roleId);

            credit = new AddCreditToMovieDAO(con, movieId, workerId, roleId).access().getOutputParam();

            // checks if the credit has been added to the movie correctly
            if (credit == null) {
                LOGGER.info("Genre successfully added to movie.");
                m = new Message("Genre added to movie.");
                res.setStatus(HttpServletResponse.SC_CREATED);
                m.toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Fatal error while adding genre to movie.");
                m = new Message("Unable to add genre to movie.", "E5A1", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (NumberFormatException ex) {
            // error while parsing parameters
            LOGGER.warn("Unable to add genre to movie: wrong format for the movie ID or genre ID.");
            m = new Message("Unable to add genre to movie: wrong format for the movie ID or genre ID.", "E4A7", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            // the genre is already associated with the movie
            if ("23505".equals(ex.getSQLState())) {
                LOGGER.warn("The genre is already associated with the movie.");
                m = new Message("The genre is already associated with the movie.", "E5A2", ex.getMessage());
                res.setStatus(HttpServletResponse.SC_CONFLICT);
                m.toJSON(res.getOutputStream());
            } else {
                // generic database error
                LOGGER.error("Unable to add genre to movie: unexpected database error.");
                m = new Message("Unable to add genre to movie: unexpected database error.", "E5A1", ex.getMessage());
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (Exception ex) {
            LOGGER.error("Unable to add genre to movie: unexpected error.");
            m = new Message("Unable to add genre to movie: unexpected error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}
