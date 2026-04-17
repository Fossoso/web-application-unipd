package it.unipd.dei.webapp.filters;

import it.unipd.dei.webapp.resource.authentication.AppUser;
import it.unipd.dei.webapp.utils.JWTUtils;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;

public class StaffFilter implements Filter {

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // Try to get user from request (set by AuthFilter) or from cookies
        AppUser loggedUser = (AppUser) req.getAttribute("AppUser");
        if (loggedUser == null) {
            loggedUser = JWTUtils.getUserFromCookies(req);
        }

        if (loggedUser != null) {
            req.setAttribute("AppUser", loggedUser);

            // Check if user has staff permissions (Role ID >= 1)
            if (loggedUser.getUserRole().getId() >= 1) {
                chain.doFilter(request, response);
            } else {
                // Logged in but not staff
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "You do not have permission to access staff resources.");
            }
        } else {
            // Not logged in
            res.sendRedirect(req.getContextPath() + "/login");
        }
    }
}