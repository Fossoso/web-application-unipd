package it.unipd.dei.webapp.database;

import it.unipd.dei.webapp.resource.Movie;
import it.unipd.dei.webapp.resource.PaginatedMovieList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Searches movies by title, genre, or worker name/surname using a text query.
 */
public final class SearchMoviesByTextDAO extends AbstractDAO<PaginatedMovieList> {

    /**
     * The SQL statement to be executed
     */
    private static final String QUERY =
        "SELECT movie_id, title, poster_pic, base_price_eur, MIN(rank) as best_rank, " +
            "COUNT(*) OVER() AS total_count " +
            "FROM (" +
            "    /* Rank 1: Title matches */ " +
            "    SELECT movie_id, title, poster_pic, base_price_eur, 1 AS rank FROM Movie WHERE title ILIKE ? " +
            "    UNION ALL " +
            "    /* Rank 2: Worker matches (Name, Surname, or Full Name) */ " +
            "    SELECT m.movie_id, m.title, m.poster_pic, m.base_price_eur, 2 AS rank " +
            "    FROM Movie m JOIN Credit c ON m.movie_id = c.movie_id " +
            "    JOIN Worker w ON c.worker_id = w.worker_id " +
            "    WHERE w.name ILIKE ? " +
            "       OR w.surname ILIKE ? " +
            "       OR (w.name || ' ' || w.surname) ILIKE ? " +
            "       OR (w.surname || ' ' || w.name) ILIKE ? " +
            "    UNION ALL " +
            "    /* Rank 3: Genre matches */ " +
            "    SELECT m.movie_id, m.title, m.poster_pic, m.base_price_eur, 3 AS rank " +
            "    FROM Movie m JOIN HasGenre hg ON m.movie_id = hg.movie_id " +
            "    JOIN Genre g ON hg.genre_id = g.genre_id WHERE g.name ILIKE ? " +
            ") AS combined_results " +
            "GROUP BY movie_id, title, poster_pic, base_price_eur " +
            "ORDER BY best_rank ASC, title ASC " +
            "LIMIT ? OFFSET ?"; // Sort by rank, then alphabetically
    
    /**
     * Search terms used to filter movies.
    */        
    private final String searchTerms;

    /**
     * The maximum number of movies to retrieve
     */
    private final int limit;

    /**
     * The number of movies to skip before starting to count towards the limit
     */
    private final int offset;
    
    /**
     * Creates a new object to search for movies in an advanced way.
     * 
     * @param con the database connection.
     * @param searchTerms the search terms.
     * @param limit the number of rows to return.
     * @param offset the number of rows to skip.
     */
    public SearchMoviesByTextDAO(final Connection con, final String searchTerms, final int limit, final int offset) {
        super(con);
        this.searchTerms = (searchTerms == null) ? "%" : "%" + searchTerms + "%";
        this.limit = limit;
        this.offset = offset;
    }

    @Override
    protected final void doAccess() throws SQLException {
        final List<Movie> movies = new ArrayList<>();
        int totalCount = 0;

        try (PreparedStatement pstmt = con.prepareStatement(QUERY)) {
            int i = 1;
            // 1. Title match
            pstmt.setString(i++, searchTerms);

            // 2. Worker matches (4 placeholders)
            pstmt.setString(i++, searchTerms); // w.name
            pstmt.setString(i++, searchTerms); // w.surname
            pstmt.setString(i++, searchTerms); // w.name || ' ' || w.surname
            pstmt.setString(i++, searchTerms); // w.surname || ' ' || w.name

            // 3. Genre match
            pstmt.setString(i++, searchTerms);

            // Limit and offset
            pstmt.setInt(i++, limit);
            pstmt.setInt(i++, offset);

            // Execute the query
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    // Consider the total count only once
                    if (movies.isEmpty()) {
                        totalCount = rs.getInt("total_count");
                    }
                    movies.add(mapRowToMovie(rs));
                }
            }
        }
        this.outputParam = new PaginatedMovieList(movies, totalCount);
    }

    /**
     * Helper method to map a ResultSet row to a Movie object.
     * Note: Only populates fields returned by the search queries.
     */
    private Movie mapRowToMovie(ResultSet rs) throws SQLException {
        return Movie.builder()
            .withId(rs.getInt("movie_id"))
            .withTitle(rs.getString("title"))
            .withPosterPic(rs.getString("poster_pic"))
            .withBasePriceEur(rs.getDouble("base_price_eur"))
            .build();
    }
}
