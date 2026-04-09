package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.database.SearchMoviesByTextDAO;
import it.unipd.dei.webapp.database.SearchMoviesByTitleDAO;
import it.unipd.dei.webapp.resource.Actions;
import it.unipd.dei.webapp.resource.Message;
import it.unipd.dei.webapp.resource.Movie;
import it.unipd.dei.webapp.resource.ResourceList;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.util.List;

/**
 * A REST resource for searching Movies by title via AJAX.
 */
public final class SearchMoviesByTitleRR extends AbstractRR {

    public SearchMoviesByTitleRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        // Ensure Actions.SEARCH_MOVIE_BY_ID (or whichever constant you use) exists in your Actions class
        super(Actions.SEARCH_MOVIE_BY_ID, req, res, con);
    }

    @Override
    protected void doServe() throws IOException {
        // 1. Extract the search parameter from the query string
        String query = req.getParameter("q");

        LOGGER.info("Searching for movies with title: " + query);

        // If query is null, default to an empty string to show the whole catalog
        if (query == null) {
            query = "";
        }

        try {
            // 2. Execute the DAO
            List<Movie> movies = new SearchMoviesByTextDAO(con, query).access().getOutputParam();


            // 3. Send the response
            if (movies != null) {
                LOGGER.info("Found " + movies.size() + " movies.");

                res.setStatus(HttpServletResponse.SC_OK);
                // ResourceList dynamically converts the List<Movie> into JSON array format
                new ResourceList<>(movies).toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Failed to retrieve movies from the database.");
                Message m = new Message("Failed to retrieve movies.", "E5A1", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (Exception ex) {
            LOGGER.error("Unexpected error while searching movies.", ex);
            Message m = new Message("Unexpected error while searching.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}