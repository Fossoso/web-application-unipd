package it.unipd.dei.webapp.filters;

import it.unipd.dei.webapp.resource.authentication.AppUser;
import it.unipd.dei.webapp.utils.JWTUtils;
import java.io.IOException;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class AuthFilter implements Filter {
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        AppUser loggedUser = JWTUtils.getUserFromCookies(req);

        if (loggedUser != null) {
            req.setAttribute("AppUser", loggedUser);
            chain.doFilter(request, response);
        } else {
            res.sendRedirect(req.getContextPath() + "/login");
        }
    }
}