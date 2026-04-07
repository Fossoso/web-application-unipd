package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.database.SearchMoviesByTitleDAO;
import it.unipd.dei.webapp.resource.Actions;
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
        super(Actions.SEARCH_MOVIE_BY_ID, req, res, con);
    }

    @Override
    protected void doServe() throws IOException {

        // 1. Extract the search parameter from the query string (e.g., ?q=batman)
        /* String query = req.getParameter("q");

        if (query == null || query.trim().isEmpty()) {
            //sendError(HttpServletResponse.SC_BAD_REQUEST, "E400", "Missing or empty search parameter 'q'.");
            return;
        }

        // 2. Execute the DAO
        //List<Movie> movies = new SearchMoviesByTitleDAO(con, query).access().getOutputParam();

        // 3. Send the response
        if (movies != null) {
            res.setStatus(HttpServletResponse.SC_OK);
            // ResourceList dynamically converts the List<Movie> into JSON array format
            new ResourceList<>(movies).toJSON(res.getOutputStream());
        } else {
            //sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "E500", "Failed to retrieve movies.");
        } */
    }
}