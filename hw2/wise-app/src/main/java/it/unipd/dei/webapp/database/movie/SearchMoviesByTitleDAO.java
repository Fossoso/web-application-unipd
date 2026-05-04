package it.unipd.dei.webapp.database.movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.database.AbstractDAO;
import it.unipd.dei.webapp.resource.movie.Movie;
import it.unipd.dei.webapp.resource.movie.MovieFactory;
import it.unipd.dei.webapp.resource.movie.PaginatedMovieList;

/**
 * Searches movies by their title.
 * @author Wise Team
 * @version 1.0
 * @since 1.0
 */
public final class SearchMoviesByTitleDAO extends AbstractDAO<PaginatedMovieList> {

    /**
     * The SQL statement to be executed.
     * Using ILIKE for case-insensitive partial matching.
     */
    private static final String STATEMENT =
            "SELECT *, " +
            "COUNT(*) OVER() AS total_count " +
            "FROM movie_with_rating " +
            "WHERE title ILIKE ? " +
            "ORDER BY title ASC " +
            "LIMIT ? OFFSET ?";

    /**
     * The title string to search for.
     */
    private final String title;

    /**
     * The maximum number of movies to retrieve
     */
    private final int limit;

    /**
     * The number of movies to skip before starting to count towards the limit
     */
    private final int offset;

    /**
     * Creates a new object to search for movies by title.
     *
     * @param con    the database connection.
     * @param title  the title of the movie.
     * @param limit  the number of rows to return.
     * @param offset the number of rows to skip.
     */
    public SearchMoviesByTitleDAO(final Connection con, final String title, final int limit, final int offset) {
        super(con);
        this.title = (title == null) ? "%" : "%" + title + "%";
        this.limit = limit;
        this.offset = offset;
    }

    @Override
    protected final void doAccess() throws SQLException {
        final List<Movie> movies = new ArrayList<>();
        int totalCount = 0;

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setString(1, title);
            pstmt.setInt(2, limit);
            pstmt.setInt(3, offset);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    // Consider the total count only once
                    if (movies.isEmpty()) {
                        totalCount = rs.getInt("total_count");
                    }
                    movies.add(MovieFactory.fromDBRow(rs));
                }
            }
        }

        LOGGER.info("Successfully retrieved %d movies matching the title: %s", movies.size(), title);
        outputParam = new PaginatedMovieList(movies, totalCount);
    }
}
