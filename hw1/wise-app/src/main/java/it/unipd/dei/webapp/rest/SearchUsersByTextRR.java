package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.database.SearchMoviesByTextDAO;
import it.unipd.dei.webapp.database.SearchUsersByTextDAO;
import it.unipd.dei.webapp.resource.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.util.List;

/**
 * A REST resource for searching Movies by title via AJAX.
 */
public final class SearchUsersByTextRR extends AbstractRR {

    public SearchUsersByTextRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        // Ensure Actions.SEARCH_MOVIE_BY_ID (or whichever constant you use) exists in your Actions class
        super(Actions.SEARCH_MOVIE_BY_ID, req, res, con); //TODO change action
    }

    @Override
    protected void doServe() throws IOException {
        // 1. Extract the search parameter from the query string
        String query = req.getParameter("q");

        LOGGER.info("Searching for users with text: " + query);

        // If query is null, default to an empty string to show the whole catalog
        if (query == null) {
            query = "";
        }

        try {
            // 2. Execute the DAO
            List<AppUser> users = new SearchUsersByTextDAO(con, query).access().getOutputParam(); //


            // 3. Send the response
            if (users != null) {
                LOGGER.info("Found " + users.size() + " users.");

                res.setStatus(HttpServletResponse.SC_OK);
                new ResourceList<>(users).toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Failed to retrieve users from the database.");
                Message m = new Message("Failed to retrieve users.", "E5A1", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (Exception ex) {
            LOGGER.error("Unexpected error while searching users.", ex);
            Message m = new Message("Unexpected error while searching.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}