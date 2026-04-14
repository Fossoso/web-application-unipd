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
 * Searches for all movies in which a specific worker participated.
 */
public final class SearchMoviesByWorkerIdDAO extends AbstractDAO<List<Movie>> {

    /**
     * The SQL statement to retrieve the movies.
     * Joins Movie with Credit to filter by the worker's unique identifier.
     */
    private static final String STATEMENT =
        "SELECT DISTINCT m.*, " +
        "ar.name AS rating_name, " +
        "ar.description AS rating_description, " +
        "ar.age AS rating_age " +
        "FROM Movie AS m " +
        "INNER JOIN AgeRating AS ar ON m.rating = ar.rating_id " +
        "INNER JOIN Credit AS c ON m.movie_id = c.movie_id " +
        "WHERE c.worker_id = ?";

    /**
     * The unique identifier of the worker.
     */
    private final Integer workerId;

    /**
     * Creates a new object to search for movies associated with a worker.
     * * @param con the database connection.
     * @param workerId the ID of the worker.
     */
    public SearchMoviesByWorkerIdDAO(final Connection con, final Integer workerId) {
        super(con);
        this.workerId = workerId;
    }

    @Override
    protected final void doAccess() throws SQLException {

        final List<Movie> movies = new ArrayList<>();

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {

            pstmt.setInt(1, workerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    movies.add(MovieFactory.fromDBRow(rs));
                }
            }

            LOGGER.info("Successfully retrieved {} movies for worker with ID {}", movies.size(), workerId);

        } catch (SQLException e) {
            LOGGER.error("Unable to search movies for worker ID {}.", workerId, e);
            throw e;
        }

        // Sets the output parameter that can be retrieved by getOutputParam()
        this.outputParam = movies;
    }
}