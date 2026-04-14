package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.resource.Movie;
import it.unipd.dei.webapp.resource.MovieFactory;

/**
 * Gets all the movies in the database.
 */
public final class GetAllMoviesDAO extends AbstractDAO<List<Movie>> {
  /**
   * The SQL statement to be executed
   */
  private static final String STATEMENT = 
    "SELECT m.*, " +
    "ar.name AS rating_name, " +
    "ar.description AS rating_description, " +
    "ar.age AS rating_age " +
    "FROM Movie AS m " +
    "INNER JOIN AgeRating AS ar ON m.rating = ar.rating_id " +
    "LIMIT ? OFFSET ?";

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
      pstmt.setInt(1, limit);
      pstmt.setInt(2, offset);

      try (ResultSet rs = pstmt.executeQuery()) {
        while(rs.next()) {
          movies.add(MovieFactory.fromDBRow(rs));
        }

        LOGGER.info("%d movies have been successfully retrieved, starting from offset %d (requested limit: %d", movies.size(), offset, limit);
      }
    }

    this.outputParam = movies;
  }
}
