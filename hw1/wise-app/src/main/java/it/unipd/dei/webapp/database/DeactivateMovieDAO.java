package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.Movie;

/**
 * Deactivates a movie in the database (logical delete) and returns the modified record.
 */
public final class DeactivateMovieDAO extends AbstractDAO<Movie> {

    /**
     * The SQL statement to be executed.
     */
    private static final String STATEMENT =
            "UPDATE Movie SET is_active = NOT is_active WHERE movie_id = ? " +
                    "RETURNING *";

    /**
     * The ID of the movie to deactivate.
     */
    private final int movieId;

    /**
     * Constructs a new DAO for deactivating a movie.
     *
     * @param con     the database connection.
     * @param movieId the ID of the movie to deactivate.
     */
    public DeactivateMovieDAO(final Connection con, final int movieId) {
        super(con);
        this.movieId = movieId;
    }

    @Override
    protected void doAccess() throws SQLException {
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setInt(1, movieId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    this.outputParam = Movie.builder()
                            .withId(rs.getInt("movie_id"))
                            .withTitle(rs.getString("title"))
                            .withSynopsis(rs.getString("synopsis"))
                            .withReleaseYear(rs.getInt("release_year"))
                            .withRunningTime(rs.getInt("running_time"))
                            // Include AgeRating mapping to prevent null references downstream
                            .withAgeRating(new AgeRating(rs.getInt("rating"), null, null, 0))
                            .withBasePriceEur(rs.getDouble("base_price_eur"))
                            .withPosterPic(rs.getString("poster_pic"))
                            .withTrailer(rs.getString("trailer"))
                            .withIsActive(rs.getBoolean("is_active"))
                            .build();

                    LOGGER.info("Movie '%s' (ID: %d) was successfully deactivated.",
                            this.outputParam.getTitle(), this.outputParam.getId());
                } else {
                    LOGGER.warn("Movie with ID %d not found for deactivation.", movieId);
                    this.outputParam = null;
                }
            }
        }
    }
}