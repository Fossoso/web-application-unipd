package it.unipd.dei.webapp.database;

import it.unipd.dei.webapp.resource.Movie;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Searches movies by title, genre name, or worker name/surname using a text query.
 */
public final class SearchMoviesByTextDAO extends AbstractDAO<List<Movie>> {

    private static final String QUERY_TITLE =
            "SELECT movie_id, title, poster_pic, base_price_eur FROM Movie WHERE title ILIKE ?";

    private static final String QUERY_GENRE =
            "SELECT DISTINCT m.movie_id, m.title, m.poster_pic, m.base_price_eur " +
                    "FROM Movie m JOIN HasGenre hg ON m.movie_id = hg.movie_id " +
                    "JOIN Genre g ON hg.genre_id = g.genre_id WHERE g.name ILIKE ?";

    private static final String QUERY_WORKER =
            "SELECT DISTINCT m.movie_id, m.title, m.poster_pic, m.base_price_eur " +
                    "FROM Movie m JOIN Credit c ON m.movie_id = c.movie_id " +
                    "JOIN Worker w ON c.worker_id = w.worker_id " +
                    "WHERE w.name ILIKE ? OR w.surname ILIKE ?";

    private final String searchTerms;

    public SearchMoviesByTextDAO(final Connection con, final String searchTerms) {
        super(con);
        this.searchTerms = (searchTerms == null) ? "" : "%" + searchTerms + "%";
    }

    @Override
    protected final void doAccess() throws SQLException {

        // Use a Set to avoid duplicate movies if they match multiple criteria
        final Set<Movie> resultSet = new LinkedHashSet<>();

        // 1. Search by Title
        try (PreparedStatement pstmt = con.prepareStatement(QUERY_TITLE)) {
            pstmt.setString(1, searchTerms);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    resultSet.add(mapRowToMovie(rs));
                }
            }
        }

        // 2. Search by Genre
        try (PreparedStatement pstmt = con.prepareStatement(QUERY_GENRE)) {
            pstmt.setString(1, searchTerms);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    resultSet.add(mapRowToMovie(rs));
                }
            }
        }

        // 3. Search by Worker
        try (PreparedStatement pstmt = con.prepareStatement(QUERY_WORKER)) {
            pstmt.setString(1, searchTerms);
            pstmt.setString(2, searchTerms);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    resultSet.add(mapRowToMovie(rs));
                }
            }
        }

        outputParam = new ArrayList<>(resultSet);
        LOGGER.info("Search for [%s] returned %d unique movies.", searchTerms, outputParam.size());
    }

    /**
     * Helper method to map a ResultSet row to a Movie object.
     * Note: Only populates fields returned by the search queries.
     */
    private Movie mapRowToMovie(ResultSet rs) throws SQLException {
        return Movie.builder()
                .withId(rs.getLong("movie_id"))
                .withTitle(rs.getString("title"))
                .withPosterPic(rs.getString("poster_pic"))
                .withBasePriceEur(rs.getDouble("base_price_eur"))
                .build();
    }
}