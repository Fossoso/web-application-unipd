package it.unipd.dei.webapp.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

import it.unipd.dei.webapp.database.AddToWishlistDAO;
import it.unipd.dei.webapp.database.RemoveFromWishlistDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AddToWishlistRR extends AbstractRR {
  
  public AddToWishlistRR(final HttpServletRequest req, final HttpServletResponse res, Connection con) {
    super(Actions.ADD_MOVIE_TO_WISHLIST, req, res, con);
  }

  @Override
  protected void doServe() throws IOException {
    Message m = null;

    try {
      final AppUser user = (AppUser) req.getSession(false).getAttribute("AppUser");
      final int userId = user.getId();

      @SuppressWarnings("unchecked")
      final Map<String, String> restParameters = (Map<String, String>) req.getAttribute("restParameters");
      final int movieId = Integer.parseInt(restParameters.get("param1"));

      LogContext.setResource(userId + ":" + movieId);

      final Boolean status = new AddToWishlistDAO(con, userId, movieId).access().getOutputParam();

      if (status == Boolean.TRUE) {
        LOGGER.info("Movie successfully added to wishlist.");
        m = new Message("Movie added to wishlist.");
        res.setStatus(HttpServletResponse.SC_CREATED);
        m.toJSON(res.getOutputStream());
      } else {
        LOGGER.error("Fatal error while adding movie to wishlist.");
        m = new Message("Unable to add movie to wishlist.", "E5A1", null);
        res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        m.toJSON(res.getOutputStream());
      }
    } catch (NumberFormatException ex) {
      LOGGER.warn("Unable to add movie to wishlist: wrong format for the movie ID");
      m = new Message("Unable to add movie to wishlist: wrong format for the movie ID", "E4A7", ex.getMessage());
      res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
      m.toJSON(res.getOutputStream());
    } catch (SQLException ex) {
      if ("23505".equals(ex.getSQLState())) {
        LOGGER.warn("The movie is already in the wishlist.");
        m = new Message("The movie is already in the wishlist.", "E5A2", ex.getMessage());
        res.setStatus(HttpServletResponse.SC_CONFLICT);
        m.toJSON(res.getOutputStream());
      } else {
        LOGGER.error("Unable to add movie to wishlist: unexpected database error.");
        m = new Message("Unable to add movie to wishlist: unexpected database error.", "E5A1", ex.getMessage());
        res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        m.toJSON(res.getOutputStream());
      }
    } catch (Exception ex) {
      LOGGER.error("Unable to add movie to wishlist: unexpected error.");
      m = new Message("Unable to add movie to wishlist: unexpected error.", "E5A1", ex.getMessage());
      res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
      m.toJSON(res.getOutputStream());
    }
  } 
}
