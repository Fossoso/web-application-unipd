package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Remove a genre from a movie.
 */
public final class RemoveGenreFromMovieDAO extends AbstractDAO<Boolean> {
  /**
   * The SQL statement to be executed
   */
  private static final String STATEMENT = "DELETE FROM HasGenre WHERE movie_id = ? AND genre_id = ?";

  /**
   * The unique identifier of the movie.
   */
  private final int movieId;

  /**
   * The unique identifier of the genre.
   */
  private final int genreId;

  /**
   * Creates a new object to remove a movie from the wishlist.
   * 
   * @param con the database connection.
   * @param userId the unique identifier of the user.
   * @param movieId the unique identifier of the movie.
   */
  public RemoveGenreFromMovieDAO(final Connection con, final int movieId, final int genreId) {
    super(con);
    this.movieId = movieId;
    this.genreId = genreId;
  }

  @Override
  protected final void doAccess() throws SQLException {

    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
      pstmt.setInt(1, movieId);
      pstmt.setInt(2, genreId);

      // returns the number of rows changed
      int rows = pstmt.executeUpdate();

      if (rows > 0) {
        outputParam = true;
        LOGGER.info("Genre %d successfully removed from the movie %d.", genreId, movieId);
      } else {
        outputParam = false;
      }
    }
  }
}
