package it.unipd.dei.webapp.servlet.users;

import it.unipd.dei.webapp.database.authentication.UpdateProfileDAO;
import it.unipd.dei.webapp.resource.authentication.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.servlet.AbstractDatabaseServlet;
import it.unipd.dei.webapp.utils.JWTUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;

/**
 * Updates the profile of a user.
 *
 * @author WISE Project Team
 * @version 1.00
 * @since 1.00
 */
public class UpdateProfileServlet extends AbstractDatabaseServlet {

    /**
     * Processes the profile update request.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @throws ServletException if any error occurs.
     * @throws IOException      if any error occurs.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        LOGGER.info("Starting profile update.");

        try {
            AppUser currentUser = (AppUser) req.getAttribute("AppUser");
            if (currentUser == null) {
                LOGGER.warn("User not logged in, but tried to update profile.");
                res.sendRedirect(req.getContextPath() + "/login");
                return;
            }

            String idString = req.getParameter("id");
            String firstName = req.getParameter("firstName");
            String lastName = req.getParameter("lastName");

            if (idString == null || firstName == null || lastName == null || firstName.trim().isEmpty() || lastName.trim().isEmpty()) {
                LOGGER.warn("Missing required fields for profile update: id=%s, firstName=%s, lastName=%s", idString, firstName, lastName);
                req.setAttribute("message", new Message("First name and last name are required.", "E400", "Missing fields."));

                String redirectUrl = "/auth/profile";
                if (idString != null && !idString.equals(String.valueOf(currentUser.getId()))) {
                    redirectUrl += "/" + idString;
                }
                req.getRequestDispatcher(redirectUrl).forward(req, res);
                return;
            }

            int id = Integer.parseInt(idString);

            // Security check: standard users can only update their own profile, unless they are staff/admin
            if (currentUser.getId() != id && currentUser.getUserRole().getId() < 1) {
                LOGGER.warn("User %s with ID %d (role %d) unauthorized to update user ID %d.",
                        currentUser.getEmail(), currentUser.getId(), currentUser.getUserRole().getId(), id);
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "You are not authorized to update this profile.");
                return;
            }

            // Determine if the active status should be changed.
            // Only Admins modifying someone else's profile can explicitly change 'active' status.
            Boolean active = null;
            if (currentUser.getUserRole().getId() == 2 && currentUser.getId() != id) {
                String activeStr = req.getParameter("active");
                active = activeStr != null && (activeStr.equalsIgnoreCase("true") || activeStr.equalsIgnoreCase("on"));
            }

            try (Connection con = getConnection()) {
                AppUser updatedUser = new UpdateProfileDAO(con, id, firstName.trim(), lastName.trim(), active).access().getOutputParam();

                if (updatedUser != null) {
                    LOGGER.info("Profile for user with ID %d successfully updated.", id);

                    // Redirect back to profile view (the specific profile if it's not the current user)
                    String redirectUrl = req.getContextPath() + "/auth/profile";
                    if (currentUser.getId() != id) {
                        redirectUrl += "/" + id;
                    }

                    // If the user updated themselves, we issue a new JWT and redirect
                    if (currentUser.getId() == id) {
                        try {
                            JWTUtils.setJWTCookieAndRedirect(updatedUser, req, res, redirectUrl);
                            return; // Important to avoid a second redirect below
                        } catch (Exception e) {
                            LOGGER.error("Unable to generate JWT after profile update.", e);
                            // If JWT generation fails, we attempt standard redirect anyway
                        }
                    }

                    res.sendRedirect(redirectUrl);
                } else {
                    LOGGER.warn("Failed to update profile for user ID %d.", id);
                    req.setAttribute("message", new Message("Update failed.", "E500", "User not found or database error."));
                    String redirectUrl = "/auth/profile";
                    if (currentUser.getId() != id) {
                        redirectUrl += "/" + id;
                    }
                    req.getRequestDispatcher(redirectUrl).forward(req, res);
                }
            }

        } catch (NumberFormatException e) {
            LOGGER.warn("Invalid ID format for profile update: %s", req.getParameter("id"));
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user ID.");
        } catch (Exception e) {
            LOGGER.error("Unable to update user profile: unexpected error occurred.", e);
            req.setAttribute("message", new Message("An error occurred while updating the profile.", "E500", e.getMessage()));
            req.getRequestDispatcher("/auth/profile").forward(req, res);
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }
}
