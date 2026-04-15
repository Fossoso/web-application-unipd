package it.unipd.dei.webapp.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.CheckLikeDAO;
import it.unipd.dei.webapp.database.CheckWishlistDAO;
import it.unipd.dei.webapp.database.SearchMovieByIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.authentication.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.Movie;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import it.unipd.dei.webapp.database.CheckActiveRentDAO;

/**
 * Searches for a movie by its ID.
 */
@WebServlet(name = "SearchMovieById", value = "/movie")
public final class SearchMovieByIdServlet extends AbstractDatabaseServlet {

  /**
   * Searches for a movie by its ID.
   * 
   * @param req the HTTP request from the client.
	 * @param res the HTTP response from the server.
   * 
   * @throws ServletException if a server-side error occurs.
   * @throws IOException if any error occurs during client/server communication.
   */
  public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
    // setup logging
    LogContext.setIPAddress(req.getRemoteAddr());
    LogContext.setAction(Actions.SEARCH_MOVIE_BY_ID);

    // request parameters and models
    Integer movieId = null;
		Movie movie = null;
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
      movie = new SearchMovieByIdDAO(getConnection(), movieId).access().getOutputParam();

      if (movie == null) {
        m = new Message("Nothing retrieved. The ID is not associated with any movie.");

        LOGGER.info("Nothing retrieved. There is no movie with ID %d", movieId);
      } else {
        isLiked = new CheckLikeDAO(getConnection(), userId, movie.getId()).access().getOutputParam();
        isInWishlist = new CheckWishlistDAO(getConnection(), userId, movie.getId()).access().getOutputParam();

        // check for active rental
        Timestamp activeRentExpiration = new CheckActiveRentDAO(getConnection(), userId, movie.getId()).access().getOutputParam();
        req.setAttribute("activeRentExpiration", activeRentExpiration);

        m = new Message("Movie successfully retrieved.");

        LOGGER.info("Movie successfully searched by ID %d. Is liked: %b. Is in wishlist: %b. Has active rent: %b.", movieId, isLiked, isInWishlist, (activeRentExpiration != null));
      }
    } catch(NumberFormatException ex) {
      // "E100" = validation error
      m = new Message("Cannot search for a movie. Invalid movie ID. Please provide a valid integer number", "E100", ex.getMessage());
        
      LOGGER.error(
        new StringFormattedMessage("Cannot search for a movie. The movie ID %d is invalid: it must be an integer", movieId), ex);
    } catch (SQLException ex) {
      // "E200" = generic system/database error
      m = new Message("Cannot search for a movie: unexpected error while accessing the database", "E200", 
        ex.getMessage());

      LOGGER.error("Cannot search for a movie: unexpected error while accessing the database", ex);
    }

    try {
      req.setAttribute("movie", movie);
      req.setAttribute("isLiked", isLiked);
      req.setAttribute("isInWishlist", isInWishlist);
      req.setAttribute("message", m);

      req.getRequestDispatcher("/WEB-INF/views/search-movie-by-id-result.jsp").forward(req, res);
    } catch (Exception ex) {
      // critical error
      LOGGER.error(new StringFormattedMessage("Unable to send response when searching for a movie by ID %d", movieId), ex);
      throw ex;
    } finally {
      // final cleaning
      LogContext.removeIPAddress();
      LogContext.removeAction();
    }
  }
}
