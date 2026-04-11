package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.database.GetMagicLinkByToken;
import it.unipd.dei.webapp.database.GetProfileByIDDAO;
import it.unipd.dei.webapp.resource.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.MagicLink;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;


public class MagicLinkValidationServlet extends AbstractDatabaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        LOGGER.info("Magic login user.");

        try {
            String pathInfo = req.getPathInfo();
            String token = pathInfo.substring(1);

            MagicLink magicLink = new GetMagicLinkByToken(getConnection(), token).access().getOutputParam();
            LOGGER.info("Received: %s!", magicLink);

            if (magicLink == null) {
                req.setAttribute("message", new Message("Il token fornito non è valido.", "E404", "Magic link not found."));
                req.getRequestDispatcher("/WEB-INF/views/passwordless-login.jsp").forward(req, res);
            } else if (magicLink.getExp().before(new java.sql.Timestamp(System.currentTimeMillis()))) {
                req.setAttribute("message", new Message("Il link di accesso è scaduto. Richiedine uno nuovo.", "E401", "Magic link expired."));
                req.getRequestDispatcher("/WEB-INF/views/passwordless-login.jsp").forward(req, res);
            } else {
                HttpSession session = req.getSession();
                AppUser loggedUser = new GetProfileByIDDAO(getConnection(), magicLink.getUser_id()).access().getOutputParam();
                session.setAttribute("AppUser", loggedUser);
                res.sendRedirect(req.getContextPath() + "/auth/profile");
            }
        } catch (SQLException e) {
            LOGGER.error("Unable to login user.", e);
            req.setAttribute("message", new Message("An error occurred while accessing the database.", "E500", e.getMessage()));
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, res);

        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }
}
