package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.database.ChangeUserRoleDAO;
import it.unipd.dei.webapp.resource.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

public class ChangeUserRoleServlet extends AbstractDatabaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        try {
            if (!verifyAdminAccess(req, res)) return;

            int targetUserId = extractUserId(req.getRequestURI());
            AppUser loggedUser = (AppUser) req.getSession().getAttribute("AppUser");

            if (targetUserId == loggedUser.getId()) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Action denied: You cannot change your own role.");
                return;
            }

            req.setAttribute("targetUserId", targetUserId);
            req.getRequestDispatcher("/WEB-INF/views/change-user-role.jsp").forward(req, res);

        } catch (Exception e) {
            LOGGER.error("Error displaying change role page.", e);
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid request format.");
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        try {
            if (!verifyAdminAccess(req, res)) return;

            int targetUserId = extractUserId(req.getRequestURI());
            AppUser loggedUser = (AppUser) req.getSession().getAttribute("AppUser");

            if (targetUserId == loggedUser.getId()) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Action denied: You cannot change your own role.");
                return;
            }

            int newRoleId = Integer.parseInt(req.getParameter("newRoleId"));
            new ChangeUserRoleDAO(getConnection(), targetUserId, newRoleId).access();
            res.sendRedirect(req.getContextPath() + "/auth/profiles");

        } catch (SQLException | NumberFormatException e) {
            LOGGER.error("Unable to change user role.", e);
            req.setAttribute("message", new Message("An error occurred while updating the role.", "E500", e.getMessage()));
            try {
                req.getRequestDispatcher("/WEB-INF/views/change-user-role.jsp").forward(req, res);
            } catch (ServletException | IOException ex) {
                LOGGER.error("Failed to forward to JSP.", ex);
            }
        } catch (Exception e) {
            LOGGER.error("Unexpected error occurred.", e);
            res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Invalid request.");
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }


    private boolean verifyAdminAccess(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("AppUser") == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return false;
        }

        AppUser loggedUser = (AppUser) session.getAttribute("AppUser");
        if (loggedUser.getUserRole().getId() != 2) { // 2 = Admin
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "You don't have permission to access this page.");
            return false;
        }
        return true;
    }


    private int extractUserId(String uri) {
        String[] parts = uri.split("/");
        for (String part : parts) {
            try {
                return Integer.parseInt(part);
            } catch (NumberFormatException ignored) {

            }
        }
        throw new IllegalArgumentException("User ID not found in URI.");
    }
}