package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.database.GetProfileByIDDAO;
import it.unipd.dei.webapp.database.GetRefundableAmountsByUserDAO;
import it.unipd.dei.webapp.database.GetRentsByUserDAO;
import it.unipd.dei.webapp.database.LoginDAO;
import it.unipd.dei.webapp.resource.AppUser;
import it.unipd.dei.webapp.resource.LogContext;
import it.unipd.dei.webapp.resource.Rent;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Displays the profile of a user.
 *
 * @author WISE Project Team
 * @version 1.00
 * @since 1.00
 */
public class ViewProfileServlet extends AbstractDatabaseServlet {

    /**
     * Displays the profile of a user.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @throws ServletException if any error occurs.
     * @throws IOException      if any error occurs.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());

        LOGGER.info("Accessing profile view.");

        try {
            HttpSession session = req.getSession(false);

            if (session == null || session.getAttribute("AppUser") == null) {
                LOGGER.warn("Unauthorized access attempt to profile view. No session or AppUser found.");
                res.sendRedirect(req.getContextPath() + "/login");
                return;
            }

            String pathInfo = req.getPathInfo();

            if (pathInfo != null && !pathInfo.equals("/")) {
                AppUser currentUser = (AppUser) session.getAttribute("AppUser");

                // Check if the user is authorized to view other profiles (role ID >= 1)
                if (currentUser.getUserRole().getId() < 1) {
                    LOGGER.warn("Unauthorized access attempt to another user's profile by user %s (role ID %d).",
                            currentUser.getEmail(), currentUser.getUserRole().getId());
                    res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "UNAUTHORIZED");
                    return;
                }

                String[] parts = pathInfo.split("/");

                if (parts.length != 2) {
                    LOGGER.warn("Malformed URL for profile view: %s. Expected /auth/profile/{id}.", pathInfo);
                    res.sendError(HttpServletResponse.SC_BAD_REQUEST, "MALFORMED URL");
                    return;
                }

                String id = parts[1];

                try {
                    int value = Integer.parseInt(id);

                    LOGGER.info("Loading profile for user ID %d.", value);

                    AppUser profile = new GetProfileByIDDAO(getConnection(), value).access().getOutputParam();
                    if (profile == null) {
                        LOGGER.warn("User profile with ID %d not found.", value);
                        res.sendError(HttpServletResponse.SC_NOT_FOUND, "USER NOT FOUND");
                        return;
                    }

                    LOGGER.info("Profile for user %s (ID %d) successfully loaded.", profile.getEmail(), value);

                    // get all the rents for the user
                    List<Rent> rents = new GetRentsByUserDAO(getConnection(), value).access().getOutputParam();

                    // get the refund status of each rent
                    Map<Integer, Double> refundableAmounts = new GetRefundableAmountsByUserDAO(getConnection(), value).access().getOutputParam();
                    req.setAttribute("refundableAmounts", refundableAmounts);


                    req.setAttribute("AppUser", profile);
                    req.setAttribute("rents", rents);
                    req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, res);
                    return; // Added return to prevent double forward
                } catch (NumberFormatException e) {
                    LOGGER.warn("Malformed URL for profile view: %s. ID is not a valid integer.", pathInfo);
                    res.sendError(HttpServletResponse.SC_BAD_REQUEST, "MALFORMED URL");
                    return;
                }
            }

            // Default: show personal profile
            AppUser currentUser = (AppUser) session.getAttribute("AppUser");
            LOGGER.info("Loading personal profile for user %s (ID %d).", currentUser.getEmail(), currentUser.getId());

            // Get the rentals history for the user
            List<Rent> rents = new GetRentsByUserDAO(getConnection(), currentUser.getId()).access().getOutputParam();

            req.setAttribute("AppUser", currentUser);
            req.setAttribute("rents", rents);
            req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, res);
        } catch (Exception e) {
            LOGGER.error("Unable to load user profile: unexpected error occurred.", e);
            res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "An error occurred while loading the profile.");
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeResource();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        doGet(req, res);
    }
}
