package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.Movie;

/**
 * Updates an existing movie's core information in the database.
 */
public final class UpdateMovieDAO extends AbstractDAO<Movie> {

    private static final String STATEMENT =
            "UPDATE Movie SET title = ?, synopsis = ?, release_year = ?, running_time = ?, " +
                    "rating = ?, base_price_eur = ?, poster_pic = ?, trailer = ?, is_active = ? " +
                    "WHERE movie_id = ? " +
                    "RETURNING *";

    private final Movie movie;

    public UpdateMovieDAO(final Connection con, final Movie movie) {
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
            pstmt.setString(1, movie.getTitle());
            pstmt.setString(2, movie.getSynopsis());
            pstmt.setInt(3, movie.getReleaseYear());
            pstmt.setInt(4, movie.getRunningTime());
            pstmt.setInt(5, movie.getAgeRating().getId());
            pstmt.setDouble(6, movie.getBasePriceEur());
            pstmt.setString(7, movie.getPosterPic());
            pstmt.setString(8, movie.getTrailer());
            pstmt.setBoolean(9, movie.getActive());
            pstmt.setInt(10, movie.getId());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    this.outputParam = movie;
                    LOGGER.info("Movie '%s' (ID: %d) successfully updated.", this.outputParam.getTitle(), this.outputParam.getId());
                } else {
                    LOGGER.warn("Movie with ID %d not found for update.", movie.getId());
                    this.outputParam = null;
                }
            }
        }
    }
}