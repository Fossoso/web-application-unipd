package it.unipd.dei.webapp.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.database.CreateAgeRatingDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Creates a new age rating in the database.
 */
@WebServlet(name = "CreateAgeRating", value = "/create-age-rating")
public final class CreateAgeRatingServlet extends AbstractDatabaseServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
    LogContext.setIPAddress(req.getRemoteAddr());

    if (!verifyRoleAccess(req, res)) return;

    req.getRequestDispatcher("/WEB-INF/views/create-age-rating.jsp").forward(req, res);
  }

  @Override
  public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    LogContext.setIPAddress(req.getRemoteAddr());
    LogContext.setAction(Actions.CREATE_AGE_RATING);

    // request parameters and models
    String name = null;
    String description = null;
		AgeRating ar = null;
		Message m = null;

    try {
      name = req.getParameter("name");
      LOGGER.info("Name%sName", name);
      name = (name != null) ? name.trim() : "";
      description = req.getParameter("description");
      description = (description != null) ? description.trim() : "";

      LogContext.setResource(name);

      ar = new AgeRating(name, description);

      m = validateInput(ar);

      ar = new CreateAgeRatingDAO(getConnection(), new AgeRating(name, description)).access().getOutputParam();

      if (ar == null) {

      } else {
        m = new Message(String.format("Age rating %s created successfully", ar.getId()));
        LOGGER.info("Age rating %s created successfully in the database", ar.getId());
        res.sendRedirect(req.getContextPath() + "/auth/profile");
      } 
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
    } finally {
      LogContext.removeIPAddress();
      LogContext.removeAction();
      LogContext.removeResource();
    }
  }

  private boolean verifyRoleAccess(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    AppUser loggedUser = (AppUser) session.getAttribute("AppUser");
    if (loggedUser.getUserRole().getId() < 1) {
      res.sendError(HttpServletResponse.SC_FORBIDDEN, "You don't have permission to access this page.");
      return false;
    }
    return true;
  }

  private Message validateInput(AgeRating ar) {
    if (ar.getName().isEmpty()) {
      return new Message("Name missing.", "E400", null);
    }
    
    if (ar.getDescription().isEmpty()) {
      return new Message("Description missing.", "E400", null);
    }

    return null;
  }
}
