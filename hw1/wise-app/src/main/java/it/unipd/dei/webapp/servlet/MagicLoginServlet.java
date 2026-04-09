package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.database.LoginDAO;
import it.unipd.dei.webapp.database.VerifyMagiclinkDao;
import it.unipd.dei.webapp.resource.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;


public class MagicLoginServlet extends AbstractDatabaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        LOGGER.info("Magic login user.");

        try {
            String pathInfo = req.getPathInfo();
            String token = pathInfo.substring(1);

            Boolean verified = new VerifyMagiclinkDao(getConnection(), token).access().getOutputParam();
            LOGGER.info("Received: %d!", verified);

            if (!verified ) {
                //TODO MANAGE ERROR!!!
                req.getRequestDispatcher("/WEB-INF/views/passwordless-login.jsp?error=true").forward(req, res);
            } else {
                HttpSession session = req.getSession();
//                session.setAttribute("AppUser", loggedUser);
                res.sendRedirect(req.getContextPath() + "/auth/profile");
            }
        } catch (SQLException e) {
            LOGGER.error("Unable to login user.", e);
            req.setAttribute("message", new Message("An error occurred while accessing the database.", "E500", e.getMessage()));
//            req.getRequestDispatcher("/login.jsp").forward(req, res);
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, res);

        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }
}
