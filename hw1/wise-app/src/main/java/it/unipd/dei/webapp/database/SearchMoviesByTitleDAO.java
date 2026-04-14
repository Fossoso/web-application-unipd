package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.resource.Movie;
import it.unipd.dei.webapp.resource.MovieFactory;

/**
 * Searches movies by their title (or part of it).
 */
public final class SearchMoviesByTitleDAO extends AbstractDAO<List<Movie>> {

    /**
     * The SQL statement(s) to be executed.
     * Using ILIKE for case-insensitive partial matching.
     */
    private static final String STATEMENT = 
        "SELECT m.*, " +
        "ar.name AS rating_name, " +
        "ar.description AS rating_description " +
        "ar.description AS rating_age " + 
        "FROM Movie AS m " +
        "INNER JOIN AgeRating AS ar ON m.rating = ar.rating_id " +
        "WHERE m.title ILIKE ? ORDER BY m.title ASC";

    /**
     * The title string to search for.
     */
    private final String title;

    /**
     * Creates a new object to search for movies by title.
     * @param con the database connection.
     * @param title the title (or keyword) of the movie.
     */
    public SearchMoviesByTitleDAO(final Connection con, final String title) {
        super(con);
        this.title = title;
    }

    @Override
    protected final void doAccess() throws SQLException {
        List<Movie> movies = new ArrayList<>();

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            // We wrap the title with % for the SQL LIKE operator
            pstmt.setString(1, "%" + title + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    movies.add(MovieFactory.fromDBRow(rs));
                }
            }
        }

        LOGGER.info("Successfully retrieved %d movies matching the title: %s", movies.size(), title);
        this.outputParam = movies;
    }
}
