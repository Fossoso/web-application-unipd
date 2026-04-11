package it.unipd.dei.webapp.filters;

import it.unipd.dei.webapp.resource.AppUser;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;

public class StaffFilter implements Filter {

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);

        // Check if user is logged in
        boolean loggedIn = (session != null && session.getAttribute("AppUser") != null);

        if (loggedIn) {
            AppUser user = (AppUser) session.getAttribute("AppUser");

            // Check if user has staff permissions (Role ID >= 1)
            if (user.getUserRole().getId() >= 1) {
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