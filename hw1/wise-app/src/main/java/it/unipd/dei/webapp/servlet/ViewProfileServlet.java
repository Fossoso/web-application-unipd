package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.resource.LogContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class ViewProfileServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        LOGGER.info("Accessing personal profile view.");

        try {
            HttpSession session = req.getSession(false);

            if (session == null || session.getAttribute("AppUser") == null) {
                LOGGER.warn("Unauthorized access attempt to profile. Redirecting to login.");
                res.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            req.setAttribute("AppUser", session.getAttribute("AppUser"));
            req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, res);
        } catch (Exception e) {
            LOGGER.error("Unable to load user profile.", e);
            res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "An error occurred while loading the profile.");

        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }
}
