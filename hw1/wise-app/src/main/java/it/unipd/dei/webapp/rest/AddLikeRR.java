package it.unipd.dei.webapp.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

import it.unipd.dei.webapp.database.catalog.AddLikeDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.authentication.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource to add 'I like' to a movie.
 */
public class AddLikeRR extends AbstractRR {
    /**
     * Creates a new REST resource to add 'I like' to a movie.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the database connection.
     */
    public AddLikeRR(final HttpServletRequest req, final HttpServletResponse res, Connection con) {
        super(Actions.ADD_LIKE_TO_MOVIE, req, res, con);
    }

    @Override
    protected void doServe() throws IOException {
        Message m = null;

        try {
            // gets the user ID from the request attribute (set by RestDispatcherServlet)
            final AppUser user = (AppUser) req.getAttribute("AppUser");
            final int userId = user.getId();

            // extracts "REST parameters" (e.g., {id} in movie/{id})
            @SuppressWarnings("unchecked") final Map<String, String> restParameters = (Map<String, String>) req.getAttribute("restParameters");
            final int movieId = Integer.parseInt(restParameters.get("param1"));

            LogContext.setResource(userId + ":" + movieId);

            final Boolean status = new AddLikeDAO(con, userId, movieId).access().getOutputParam();

            // checks if 'I like' has been added to the movie correctly
            if (status == Boolean.TRUE) {
                LOGGER.info("'I like' successfully added to the movie.");
                m = new Message("'I like' added to the movie.");
                res.setStatus(HttpServletResponse.SC_CREATED);
                m.toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Fatal error while adding 'I like' to the movie.");
                m = new Message("Unable to add 'I like' to the movie.", "E5A1", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (NumberFormatException ex) {
            // error while parsing parameters
            LOGGER.warn("Unable to add 'I like' to the movie: wrong format for the movie ID.");
            m = new Message("Unable to add 'I like' to the movie: wrong format for the movie ID.", "E4A7", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            // the movie is already liked
            if ("23505".equals(ex.getSQLState())) {
                LOGGER.warn("The movie is already liked.");
                m = new Message("The movie is already liked.", "E5A2", ex.getMessage());
                res.setStatus(HttpServletResponse.SC_CONFLICT);
                m.toJSON(res.getOutputStream());
            } else {
                // generic database error
                LOGGER.error("Unable to add 'I like' to the movie: unexpected database error.");
                m = new Message("Unable to add 'I like' to the movie: unexpected database error.", "E5A1", ex.getMessage());
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (Exception ex) {
            LOGGER.error("Unable to add 'I like' to the movie: unexpected error.");
            m = new Message("Unable to add 'I like' to the movie: unexpected error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}
