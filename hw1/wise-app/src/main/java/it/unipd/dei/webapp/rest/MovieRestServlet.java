package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.servlet.AbstractRestRouterServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.Connection;

/**
 * Mapped to /api/movie/*
 * All AJAX traffic related to movies passes through here.
 */
@WebServlet(name = "MovieRestServlet", urlPatterns = {"/api/movie/*"})
public class MovieRestServlet extends AbstractRestRouterServlet {

    @Override
    protected boolean dispatch(HttpServletRequest req, HttpServletResponse res, String method, String pathInfo) throws Exception {

        // Try-with-resources ensures the connection is safely returned to the pool
        try (Connection con = getConnection()) {

            // Endpoint: GET /api/movie/search?q=keyword
            if (method.equals("GET") && pathInfo.equals("/search")) {
                new SearchMoviesByTitleRR(req, res, con).serve();
                return true;
            }

            // Example for reading a single movie: GET /api/movie/123
            // if (method.equals("GET") && pathInfo.matches("^/\\d+$")) { ... }

            // Example for adding to wishlist: POST /api/movie/123/wishlist
            // if (method.equals("POST") && pathInfo.matches("^/\\d+/wishlist$")) { ... }
        }

        return false; // Triggers the 404 in the AbstractRestRouterServlet
    }
}
