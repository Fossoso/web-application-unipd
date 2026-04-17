package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.Movie;

/**
 * Inserts a new movie into the database, handling the age rating and initial active status.
 * Retrieves the auto-generated ID and the full record upon successful insertion.
 */
public final class CreateMovieDAO extends AbstractDAO<Movie> {

    /**
     * SQL statement to insert a movie.
     * Note: 'rating' is a foreign key to AgeRating(rating_id).
     */
    private static final String STATEMENT =
            "INSERT INTO Movie (title, synopsis, release_year, running_time, rating, base_price_eur, poster_pic, trailer, is_active) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                    "RETURNING *";

    private final Movie movie;

    /**
     * Creates a new DAO for movie insertion.
     * * @param con the database connection.
     *
     * @param movie the movie object containing data to be stored.
     * @throws NullPointerException if the movie is null.
     */
    public CreateMovieDAO(final Connection con, final Movie movie) {
        super(con);

        if (movie == null) {
            LOGGER.error("The movie cannot be null.");
            throw new NullPointerException("The movie cannot be null.");
        }

        this.movie = movie;
    }

    @Override
    protected void doAccess() throws SQLException {
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            // Mapping Movie object fields to SQL parameters
            pstmt.setString(1, movie.getTitle());
            pstmt.setString(2, movie.getSynopsis());
            pstmt.setInt(3, movie.getReleaseYear());
            pstmt.setInt(4, movie.getRunningTime());
            pstmt.setInt(5, movie.getAgeRating().getId()); // Foreign key to AgeRating
            pstmt.setDouble(6, movie.getBasePriceEur());
            pstmt.setString(7, movie.getPosterPic());
            pstmt.setString(8, movie.getTrailer());
            // New movies are active by default or based on object status
            pstmt.setBoolean(9, movie.getActive());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    this.outputParam = Movie.builder()
                            .withId(rs.getInt("movie_id"))
                            .withTitle(rs.getString("title"))
                            .withSynopsis(rs.getString("synopsis"))
                            .withReleaseYear(rs.getInt("release_year"))
                            .withRunningTime(rs.getInt("running_time"))
                            .withAgeRating(new AgeRating(rs.getInt("rating"), null, null, 0))
                            .withBasePriceEur(rs.getDouble("base_price_eur"))
                            .withPosterPic(rs.getString("poster_pic"))
                            .withTrailer(rs.getString("trailer"))
                            .withIsActive(rs.getBoolean("is_active"))
                            .build();

                    LOGGER.info("Movie '%s' successfully created with ID %d.",
                            outputParam.getTitle(), outputParam.getId());
                }
            }
        }
    }
}