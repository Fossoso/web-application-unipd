package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.Movie;

/**
 * Searches for all movies in which a specific worker participated.
 * Based on the Credit ternary relationship.
 */
public final class SearchMoviesByWorkerIdDAO extends AbstractDAO<List<Movie>> {

    /**
     * The SQL statement to be executed.
     * Joins Movie with Credit to filter by worker_id and joins with AgeRating for complete movie data.
     */
    private static final String STATEMENT =
            "SELECT DISTINCT m.*, ar.name AS rating_name, ar.description AS rating_description " +
                    "FROM Movie AS m " +
                    "INNER JOIN Credit AS c ON m.movie_id = c.movie_id " +
                    "INNER JOIN AgeRating AS ar ON m.rating = ar.rating_id " +
                    "WHERE c.worker_id = ?";

    /**
     * The unique identifier of the worker.
     */
    private final Long workerId;

    /**
     * Creates a new object to search for movies by worker ID.
     * @param con the database connection.
     * @param workerId the ID of the worker.
     */
    public SearchMoviesByWorkerIdDAO(final Connection con, final Long workerId) {
        super(con);
        this.workerId = workerId;
    }

    @Override
    protected final void doAccess() throws SQLException {

        PreparedStatement pstmt = null;
        ResultSet rs = null;

        // results of the search
        final List<Movie> movies = new ArrayList<>();

        try {
            pstmt = con.prepareStatement(STATEMENT);
            pstmt.setLong(1, workerId);

            rs = pstmt.executeQuery();

            while (rs.next()) {
                // new movie object
                Movie movie = Movie.builder()
                        .withId(rs.getLong("movie_id"))
                        .withTitle(rs.getString("title"))
                        .withSynopsis(rs.getString("synopsis"))
                        .withReleaseYear(rs.getInt("release_year"))
                        .withRunningTime(rs.getInt("running_time"))
                        .withAgeRating(new AgeRating(rs.getString("rating_name"), rs.getString("rating_description")))
                        .withBasePriceEur(rs.getDouble("base_price_eur"))
                        .withPosterPic(rs.getString("poster_pic"))
                        .withTrailer(rs.getString("trailer"))
                        .build();

                movies.add(movie); // we add every movie to the list
            }

            LOGGER.info("Successfully retrieved %d movies for worker with ID %d", movies.size(), workerId);
        } finally {
            if (rs != null) {
                rs.close();
            }

            if (pstmt != null) {
                pstmt.close();
            }
        }

        this.outputParam = movies; // Sets the output parameter that can be retrieved by getOutputParam()
    }
}