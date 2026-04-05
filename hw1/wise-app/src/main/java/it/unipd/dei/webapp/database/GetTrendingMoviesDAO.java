package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.resource.Movie;

/**
 * Gets the trending movies in the database.
 */
public class GetTrendingMoviesDAO extends AbstractDAO<List<Movie>> {
  /**
   * The SQL statement to be executed
   */
  private static final String STATEMENT = "SELECT Movie.*, COUNT(Likes.movie) AS likes_count FROM Movie LEFT JOIN Likes ON Movie.movie_id = Likes.movie AND Likes.hasLiked = 1 GROUP BY Movie.movie_id ORDER BY Movie.release_year DESC, likes_count DESC LIMIT ?";

  /**
   * The maximum number of movies to retrieve
   */
  private final int limit;

  /**
   * Creates a new object to get the trending movies in the database.
   * 
   * @param con the database connection.
   * @param limit the number of rows to return.
   */
  public GetTrendingMoviesDAO(final Connection con, int limit) {
    super(con);
    this.limit = limit;
  }

  protected final void doAccess() throws SQLException {

    List<Movie> movies = new ArrayList<>();

    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
      pstmt.setLong(1, limit);

      try (ResultSet rs = pstmt.executeQuery()) {
        while(rs.next()) {
          movies.add(
            Movie.builder()
              .withId(rs.getLong("movie_id"))
              .withTitle(rs.getString("title"))
              .withBasePriceEur(rs.getDouble("base_price_eur"))
              .withPosterPic(rs.getString("poster_pic"))
              .build()
          );
        }

        LOGGER.info("%d trending movies have been successfully retrieved (requested limit: %d", movies.size(), limit);
      }
    }

    this.outputParam = movies;
  }
}
