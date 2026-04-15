package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Adds a relationship between a movie and a genre in the database.
 * This class persists the association within the 'HasGenre' table.
 */
public final class AddGenreToMovieDAO extends AbstractDAO<Boolean> {

    /**
     * The SQL statement to be executed for inserting the relationship.
     * Table: HasGenre (movie_id, genre_id)
     */
    private static final String STATEMENT = "INSERT INTO HasGenre (movie_id, genre_id) VALUES (?, ?)";

    /**
     * The unique identifier of the movie.
     */
    private final int movieId;

    /**
     * The unique identifier of the genre.
     */
    private final int genreId;

    /**
     * Creates a new object to associate a movie with a specific genre.
     * @param con the database connection to be used.
     * @param movieId the unique identifier of the movie.
     * @param genreId the unique identifier of the genre.
     */
    public AddGenreToMovieDAO(final Connection con, final int movieId, final int genreId) {
        super(con);
        this.movieId = movieId;
        this.genreId = genreId;
    }

    /**
     * Executes the SQL statement to link the movie and the genre.
     * * @throws SQLException if an error occurs while accessing the database.
     */
    @Override
    protected final void doAccess() throws SQLException {

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            // Set the movie ID in the first placeholder
            pstmt.setInt(1, movieId);
            // Set the genre ID in the second placeholder
            pstmt.setInt(2, genreId);

            // Execute the update and get the number of affected rows
            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                  // Relationship successfully created
                  outputParam = true;
                  LOGGER.info("Genre %d successfully associated with movie %d.", genreId, movieId);
              } else {
                  // No rows were inserted
                  outputParam = false;
                  LOGGER.warn("Failed to associate genre %d with movie %d.", genreId, movieId);
              }
        } catch (SQLException e) {
            // Log the error and rethrow to be handled by the caller
            LOGGER.error("Unable to associate movie %d with genre %d.", movieId, genreId, e);
            throw e;
        }
    }
}