package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.resource.Movie;

/**
 * Gets all the movies in the database.
 */
public final class GetAllMoviesDAO extends AbstractDAO<List<Movie>> {
  /**
   * The SQL statement to be executed
   */
  private static final String STATEMENT = "SELECT * FROM Movie LIMIT ? OFFSET ?";

  /**
   * The maximum number of movies to retrieve
   */
  private final int limit;

  /**
   * The number of movies to skip before starting to count towards the limit
   */
  private final int offset;

  /**
   * Creates a new object to get all the movies in the database.
   * 
   * @param con the database connection.
   * @param limit the number of rows to return.
   * @param offset the number of rows to skip.
   */
  public GetAllMoviesDAO(final Connection con, int limit, int offset) {
    super(con);
    this.limit = limit;
    this.offset = offset;
  }

  @Override
  protected final void doAccess() throws SQLException {

    List<Movie> movies = new ArrayList<>();

    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
      pstmt.setLong(1, limit);
      pstmt.setLong(2, offset);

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

        LOGGER.info("%d movies have been successfully retrieved, starting from offset %d (requested limit: %d", movies.size(), offset, limit);
      }
    }

    this.outputParam = movies;
  }
}
