package it.unipd.dei.webapp.servlet;


import it.unipd.dei.webapp.database.RegisterDAO;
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


public class RegisterServlet  extends AbstractDatabaseServlet  {
    /**
     * Displays the register page.
     *
     * @param request the HTTP request.
     * @param response the HTTP response.
     * @throws ServletException if any error occurs.
     * @throws IOException      if any error occurs.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        AppUser loggedUser = JWTUtils.getUserFromCookies(request);

        boolean loggedIn = (loggedUser != null);

        if (loggedIn) {
            response.sendRedirect(request.getContextPath() + "/auth/profile");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        LOGGER.info("Register user.");

        try {
            String email = req.getParameter("email");
            String password = req.getParameter("password");
            String firstName = req.getParameter("firstName");
            String lastName = req.getParameter("lastName");

            if (firstName != null && firstName.trim().isEmpty()) {
                firstName = null;
            }
            if (lastName != null && lastName.trim().isEmpty()) {
                lastName = null;
            }

            AppUser newUser = new AppUser.UserBuilder()
                    .email(email)
                    .password(password)
                    .firstName(firstName)
                    .lastName(lastName)
                    .build();

            RegisterDAO registerDAO = new RegisterDAO(getConnection(), newUser);
            AppUser registeredUser = registerDAO.access().getOutputParam();

            if (registeredUser == null) {
                if (registerDAO.isDuplicateEmail()) {
                    req.setAttribute("message", new Message("Email already registered. Please login.", "E409", null));
                } else {
                    req.setAttribute("message", new Message("Registration failed. Please try again.", "E500", null));
                }
                req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, res);
            } else {
                try {
                    JWTUtils.setJWTCookieAndRedirect(registeredUser, req, res, req.getContextPath() + "/auth/auth.jsp");
                } catch (Exception e) {
                    LOGGER.error("Unable to generate JWT after registration.", e);
                    res.sendRedirect(req.getContextPath() + "/login");
                }
            }

        } catch (SQLException e) {
            LOGGER.error("Unable to register user.", e);
            req.setAttribute("message", new Message("An error occurred while accessing the database.", "E500", e.getMessage()));
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, res);

        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }
}
