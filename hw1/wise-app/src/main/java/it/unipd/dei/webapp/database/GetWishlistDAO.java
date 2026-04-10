package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.resource.Movie;

/**
 * Gets all the movies in the wishlist.
 */
public class GetWishlistDAO extends AbstractDAO<List<Movie>> {
  /**
   * The SQL statement to be executed
   */
  private static final String STATEMENT = "SELECT * FROM Movie INNER JOIN Wishlist ON Movie.movie_id = Wishlist.movie_id WHERE Wishlist.user_id = ?";

  /**
   * The unique identifier of the user.
   */
  private final int userId;

  /**
   * Creates a new object to get all the movies in the wishlist.
   * 
   * @param con the database connection.
   * @param userId the unique identifier of the user.
   */
  public GetWishlistDAO(final Connection con, int userId) {
    super(con);
    this.userId = userId;
  }

  @Override
  protected final void doAccess() throws SQLException {

    List<Movie> movies = new ArrayList<>();

    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
      pstmt.setInt(1, userId);

      try (ResultSet rs = pstmt.executeQuery()) {
        while(rs.next()) {
          movies.add(
            Movie.builder()
              .withId(rs.getInt("movie_id"))
              .withTitle(rs.getString("title"))
              .withBasePriceEur(rs.getDouble("base_price_eur"))
              .withPosterPic(rs.getString("poster_pic"))
              .build()
          );
        }

        LOGGER.info("Successfully retrieved movies from the wishlist of user %d", userId);
      }
    }

    this.outputParam = movies;
  }
}
