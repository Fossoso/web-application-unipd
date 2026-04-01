package it.unipd.dei.webapp.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.SearchMovieByIdDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.Credit;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.Movie;
import it.unipd.dei.webapp.resource.Worker;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Searches for a movie by its ID.
 */
@WebServlet(name = "SearchMovieById", value = "/search-movie-by-id")
public final class SearchMovieByIdServlet extends AbstractDatabaseServlet {

  /**
   * Searches for a movie by its ID.
   * 
   * @param req the HTTP request from the client.
	 * @param res the HTTP response from the server.
   * 
   * @throws IOException if any error occurs during client/server communication.
   */
  public void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    // setup logging
    LogContext.setIPAddress(req.getRemoteAddr());
    LogContext.setAction(Actions.SEARCH_MOVIE_BY_ID);

    // request parameters and models
    Long id = null;
		Movie movie = null;
		Message m = null;

    // business logic and database access
    try {
      // retrieves the request parameter
      id = Long.parseLong(req.getParameter("id"));

      // perform the operation on the database
      movie = new SearchMovieByIdDAO(getConnection(), id).access().getOutputParam();

      if (movie == null) {
        m = new Message("Nothing retrieved. The ID is not associated with any movie.");

        LOGGER.info("Nothing retrieved. There is no movie with ID %d", id);
      } else {
        m = new Message("Movie successfully retrieved.");

        LOGGER.info("Movied successfully searched by ID %d", id);
      }
    } catch(NumberFormatException ex) {
      // "E100" = validation error
      m = new Message("Cannot search for a movie. Invalid movie ID. Please provide a valid integer number", "E100", ex.getMessage());
        
      LOGGER.error(
        new StringFormattedMessage("Cannot search for a movie. The movie ID %d is invalid: it must be an integer", id), ex);
    } catch (SQLException ex) {
      // "E200" = generic system/database error
      m = new Message("Cannot search for a movie: unexpected error while accessing the database", "E200", 
        ex.getMessage());

      LOGGER.error("Cannot search for a movie: unexpected error while accessing the database", ex);
    }

    // generating the HTML response
    try {
      res.setContentType("text/html; charset=utf-8");

      // get a stream to write the response
      PrintWriter out = res.getWriter();

      out.printf("<!DOCTYPE html>%n");

      out.printf("<html lang=\"en\">%n");
      out.printf("<head>%n");
      out.printf("<meta charset=\"utf-8\">%n");
      out.printf("<title>Search Movie</title>%n");
      out.printf("</head>%n");

      out.printf("<body>%n");
      out.printf("<h1>Search Movie</h1>%n");
      out.printf("<hr>%n");

      if (m.isError()) {
        out.printf("<ul>%n");
        out.printf("<li>Error code: %s</li>%n", m.getErrorCode());
        out.printf("<li>Message: %s</li>%n", m.getMessage());
        out.printf("<li>Details: %s</li>%n", m.getErrorDetails());
        out.printf("</ul>%n");
      } else if (movie == null) {
        out.printf("<p>%s</p>%n", m.getMessage());
      } else {
        out.printf("<p>%s</p>%n", m.getMessage());
        // build the path to access the image
        String posterPath = req.getContextPath() + "/uploads/" + movie.getPosterPic();
        out.printf("<img src=\"%s\" width=\"200\" height=\"300\" alt=\"Poster of %s\">%n", posterPath, movie.getTitle());
        out.printf("<ul>%n");
        out.printf("<li>Title: %s</li>%n", movie.getTitle());
        out.printf("<li>Synopsis: %s</li>%n", movie.getSynopsis());
        out.printf("<li>Release Year: %s</li>%n", movie.getReleaseYear());
        out.printf("<li>Running Time: %s</li>%n", movie.getRunningTime());
        out.printf("<li>Age Classification:</li>%n");
        out.printf("<ul>%n");
        out.printf("<li>%s</li>%n", movie.getAgeRating().getName());
        out.printf("<li>%s</li>%n", movie.getAgeRating().getDescription());
        out.printf("</ul>%n");
        out.printf("<li>Genres:</li>%n");
        out.printf("<ul>%n");
        for (int i = 0; i < movie.getGenres().size(); i++) {
          out.printf("<li>%s</li>%n", movie.getGenres().get(i).getName());
        }
        out.printf("</ul>%n");
        out.printf("<li>Audio Languages:</li>%n");
        out.printf("<ul>%n");
        for (int i = 0; i < movie.getAudios().size(); i++) {
          out.printf("<li>%s</li>%n", movie.getAudios().get(i).getName());
        }
        out.printf("</ul>%n");
        out.printf("<li>Subtitle Languages:</li>%n");
        out.printf("<ul>%n");
        for (int i = 0; i < movie.getSubtitles().size(); i++) {
          out.printf("<li>%s</li>%n", movie.getSubtitles().get(i).getName());
        }
        out.printf("</ul>%n");
        out.printf("<li>Cast:</li>%n");
        out.printf("<ul>%n");
        List<Credit> credits = movie.getCredits();
        for (int i = 0; i < credits.size(); i++) {
          Credit credit = (movie.getCredits().get(i));
          if ("actor".equals(credit.getRole().getName().toLowerCase())) {
            Worker worker = credit.getWorker();
            out.printf("<li>%s %s</li>%n", worker.getName(), worker.getSurname()); 
          }
        }
        out.printf("</ul>%n");
        out.printf("<li>Base Price: %s</li>%n", movie.getBasePriceEur());
        out.printf("</ul>%n");
        out.printf("<iframe width=\"560\" height=\"315\" src=\"https://www.youtube.com/embed/%s\" title=\"YouTube video player\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share\" referrerpolicy=\"strict-origin-when-cross-origin\" allowfullscreen></iframe>%n", movie.getTrailer());
      }
      
      out.printf("</body>%n");

      out.printf("</html>%n");

      // flush the output stream buffer
      out.flush();
      
      // close the output stream
      out.close();
    } catch (IOException ex) {
      // critical error
      LOGGER.error(new StringFormattedMessage("Unable to send response when searching for a movie by ID %d", id), ex);
      throw ex;
    } finally {
      // final cleaning
      LogContext.removeIPAddress();
      LogContext.removeAction();
    }
  }
}
