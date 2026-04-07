package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Add a movie to the wishlist.
 */
public final class AddToWishlistDAO extends AbstractDAO<Boolean> {
  /**
   * The SQL statement to be executed
   */
  private static final String STATEMENT = "INSERT INTO Wishlist (user_id, movie_id) VALUES (?, ?)";

  /**
   * The unique identifier of the user.
   */
  private final int userId;

  /**
   * The unique identifier of the movie.
   */
  private final int movieId;

  /**
   * Creates a new object to add a movie to the wishlist.
   * 
   * @param con the database connection.
   */
  public AddToWishlistDAO(final Connection con, final int userId, final int movieId) {
    super(con);
    this.userId = userId;
    this.movieId = movieId;
  }

  @Override
  protected final void doAccess() throws SQLException {

    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
      pstmt.setInt(1, userId);
      pstmt.setInt(2, movieId);

      int rows = pstmt.executeUpdate();

      if (rows > 0) {
        outputParam = true;
        LOGGER.info("Movie %d successfully added to wishlist for user %d.", movieId, userId);
      } else {
        outputParam = false;
      }
    }
  }
}
