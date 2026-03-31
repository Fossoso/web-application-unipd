package it.unipd.dei.webapp.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.CreateAgeRatingDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Creates a new age rating in the database.
 */
@WebServlet(name = "CreateAgeRating", value = "/create_age_rating")
public final class CreateAgeRatingServlet extends AbstractDatabaseServlet {

  /**
   * Creates a new age rating in the database.
   * 
   * @param req the HTTP request from the client.
	 * @param res the HTTP response from the server.
   * 
   * @throws IOException if any error occurs during client/server communication.
   */
  public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    // setup logging
    LogContext.setIPAddress(req.getRemoteAddr());
    LogContext.setResource(Actions.CREATE_AGE_RATING);

    // request parameters and models
    String name = null;
    String description = null;
		AgeRating ar = null;
		Message m = null;

    // business logic and database access
    try {
      // hardcoded data
      name = "PG-13";
      description = "Some material may be inappropriate for children under 13.";

      // update log context
      LogContext.setResource(name);

      ar = new AgeRating(name, description);

      // perform the operation on the database
      new CreateAgeRatingDAO(getConnection(), ar).access();

      m = new Message(String.format("Age rating %s created successfully", name));

      LOGGER.info("Age rating %s created successfully in the database", name);
    } catch (SQLException ex) {
      // "23505" = Unique Violation
      if ("23505".equals(ex.getSQLState())) {
        // "E300" = business error
        m = new Message(String.format("Cannot create the age rating: %s already exists", name), "E300", 
          ex.getMessage());
        
        LOGGER.error(
          new StringFormattedMessage("Cannot create the age rating: %s already exists ", name), 
          ex);
      } else {
        // "E200" = generic system/database error
        m = new Message("Cannot create the age rating: unexpected error while accessing the database", "E200", 
          ex.getMessage());

        LOGGER.error("Cannot create the age rating: unexpected error while accessing the database", ex);
      }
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
      out.printf("<title>Create Age Rating</title>%n");
      out.printf("</head>%n");

      out.printf("<body>%n");
      out.printf("<h1>Create Age Rating</h1>%n");
      out.printf("<hr>%n");

      if (m.isError()) {
        out.printf("<ul>%n");
        out.printf("<li>Error code: %s</li>%n", m.getErrorCode());
        out.printf("<li>Message: %s</li>%n", m.getMessage());
        out.printf("<li>Details: %s</li>%n", m.getErrorDetails());
        out.printf("</ul>%n");
      } else {
        out.printf("<p>%s</p>%n", m.getMessage());
        out.printf("<ul>%n");
        out.printf("<li>Name: %s</li>%n", ar.getName());
        out.printf("<li>Description: %s</li>%n", ar.getDescription());
        out.printf("</ul>%n");
      }
      
      out.printf("</body>%n");

      out.printf("</html>%n");

      // flush the output stream buffer
      out.flush();
      
      // close the output stream
      out.close();
    } catch (IOException ex) {
      // critical error
      LOGGER.error(new StringFormattedMessage("Unable to send response when creating the age rating %s", name), ex);
      throw ex;
    } finally {
      // final cleaning
      LogContext.removeIPAddress();
      LogContext.removeAction();
      LogContext.removeResource();
    }
  }
}
