package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.database.LoginDAO;
import it.unipd.dei.webapp.resource.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.utils.JWTUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;


public class LoginServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        AppUser loggedUser = JWTUtils.getUserFromCookies(request);

        boolean loggedIn = (loggedUser != null);

        if (loggedIn) {
            response.sendRedirect(request.getContextPath() + "/auth/auth.jsp");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        LOGGER.info("Login user.");

        try {
            String email = req.getParameter("email");
            String password = req.getParameter("password");

            AppUser loggedUser = new LoginDAO(getConnection(), new AppUser(email, password)).access().getOutputParam();
            LOGGER.info("Received: %s!", loggedUser);

            if (loggedUser == null) {
//                res.sendRedirect(req.getContextPath() + "/login.jsp?error=true");
                req.getRequestDispatcher("/WEB-INF/views/login.jsp?error=true").forward(req, res);
            } else {
                try {
                    JWTUtils.setJWTCookieAndRedirect(loggedUser, req, res, req.getContextPath() + "/auth/profile");
                } catch (Exception e) {
                    LOGGER.error("Unable to generate JWT.", e);
                    req.setAttribute("message", new Message("An error occurred while generating the authentication token.", "E500", e.getMessage()));
                    req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, res);
                }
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
