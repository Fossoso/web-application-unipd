package it.unipd.dei.webapp.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;

import it.unipd.dei.webapp.database.rentals.GetActiveRentalsDAO;
import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.catalog.CheckLikeDAO;
import it.unipd.dei.webapp.database.catalog.CheckWishlistDAO;
import it.unipd.dei.webapp.database.GetMovieDetailsDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.authentication.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.Movie;
import it.unipd.dei.webapp.resource.MovieDetails;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Searches for a movie by its ID.
 */
public final class GetMovieDetailsServlet extends AbstractDatabaseServlet {

    /**
     * Searches for a movie by its ID.
     *
     * @param req the HTTP request from the client.
     * @param res the HTTP response from the server.
     * @throws ServletException if a server-side error occurs.
     * @throws IOException      if any error occurs during client/server communication.
     */
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        // setup logging
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.SEARCH_MOVIE_BY_ID);

        // request parameters and models
        Integer movieId = null;
        MovieDetails movieDetails = null;
        Message m = null;
        Boolean isLiked = false;
        Boolean isInWishlist = false;

        // business logic and database access
        try {
            // retrieves the request parameter
            movieId = Integer.parseInt(req.getParameter("id"));

            // gets the user ID from the request attribute (set by AuthFilter)
            final AppUser user = (AppUser) req.getAttribute("AppUser");
            final int userId = user.getId();

            // perform the operation on the database
            movieDetails = new GetMovieDetailsDAO(getConnection(), movieId).access().getOutputParam();

            if (movieDetails == null) {
                m = new Message("The requested movie is not available.", "E404", null);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                LOGGER.info("The movie with ID %d is not avialable.", movieId);
            } else {
                Movie movie = movieDetails.getMovie();
                isLiked = new CheckLikeDAO(getConnection(), userId, movie.getId()).access().getOutputParam();
                isInWishlist = new CheckWishlistDAO(getConnection(), userId, movie.getId()).access().getOutputParam();

                // check for active rental
                Timestamp activeRentExpiration = new GetActiveRentalsDAO(getConnection(), userId, movie.getId()).access().getOutputParam();
                req.setAttribute("activeRentExpiration", activeRentExpiration);

                m = new Message("Movie details successfully retrieved.");

                LOGGER.info("Movie details successfully retrieved by ID %d. Is movie liked: %b. Is movie in wishlist: %b. Has movie an active rent: %b.", movieId, isLiked, isInWishlist, (activeRentExpiration != null));
            }
        } catch (NumberFormatException ex) {
            // "E100" = validation error
            m = new Message("Cannot search for movie details. Invalid movie ID. Please provide a valid integer number", "E100", ex.getMessage());

            LOGGER.error(
                    new StringFormattedMessage("Cannot search for movie details. The movie ID %d is invalid: it must be an integer", movieId), ex);
        } catch (SQLException ex) {
            // "E200" = generic system/database error
            m = new Message("Cannot search for movie details: unexpected error while accessing the database", "E200",
                    ex.getMessage());

            LOGGER.error("Cannot search for movie details: unexpected error while accessing the database", ex);
        }

        try {
            req.setAttribute("movieDetails", movieDetails);
            req.setAttribute("isLiked", isLiked);
            req.setAttribute("isInWishlist", isInWishlist);
            req.setAttribute("message", m);

            req.getRequestDispatcher("/WEB-INF/views/movie-details.jsp").forward(req, res);
        } catch (Exception ex) {
            // critical error
            LOGGER.error(new StringFormattedMessage("Unable to send response when searching for movie details by ID %d", movieId), ex);
            throw ex;
        } finally {
            // final cleaning
            LogContext.removeIPAddress();
            LogContext.removeAction();
        }
    }
}
