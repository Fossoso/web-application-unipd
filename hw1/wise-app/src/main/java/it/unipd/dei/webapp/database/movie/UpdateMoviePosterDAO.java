package it.unipd.dei.webapp.database.movie;

import it.unipd.dei.webapp.database.AbstractDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Updates only the poster path for a newly created or modified movie.
 */
public final class UpdateMoviePosterDAO extends AbstractDAO<Void> {

    private static final String STATEMENT = "UPDATE Movie SET poster_pic = ? WHERE movie_id = ?";

    private final int movieId;
    private final String posterPath;

    public UpdateMoviePosterDAO(final Connection con, final int movieId, final String posterPath) {
        super(con);
        this.movieId = movieId;
        this.posterPath = posterPath;
    }

    @Override
    protected void doAccess() throws SQLException {
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setString(1, posterPath);
            pstmt.setInt(2, movieId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                LOGGER.info("Poster path for movie ID %d successfully updated to %s.", movieId, posterPath);
            } else {
                LOGGER.warn("Movie with ID %d not found. Poster path update failed.", movieId);
            }
        }
    }
}