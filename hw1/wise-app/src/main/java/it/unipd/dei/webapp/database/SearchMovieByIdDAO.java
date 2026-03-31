package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.DBHealthCheck;
import it.unipd.dei.webapp.resource.Movie;

/**
 * Search a movie by its unique identifier.
 */
public final class SearchMovieByIdDAO extends AbstractDAO<Movie> {
  /**
   * The SQL statement(s) to be executed
   */
  private static final String STATEMENT = "SELECT *, AgeRating.name AS rating_name, AgeRating.description AS rating_description FROM Movie INNER JOIN AgeRating ON Movie.rating = AgeRating.rating_id WHERE Movie.movie_id = ?";

  /**
   * The unique identifier of the movie
   */
  private final Long id;

  /**
   * Creates a new object to search for a movie by ID.
   * 
   * @param con the database connection.
   * @param id the id of the movie.
   */
  public SearchMovieByIdDAO(final Connection con, final Long id) {
    super(con);
    this.id = id;
  }

  @Override
  protected final void doAccess() throws SQLException {

    PreparedStatement pstmt = null;
    ResultSet rs = null;
    Movie movie = null;

    try {
      pstmt = con.prepareStatement(STATEMENT);
      pstmt.setLong(1, id);

      rs = pstmt.executeQuery();

      if (rs.next()) {
        movie = Movie.builder()
          .withId(rs.getLong("movie_id"))
          .withTitle(rs.getString("title"))
          .withSynopsis(rs.getString("synopsis"))
          .withReleaseYear(rs.getInt("release_year"))
          .withRunningTime(rs.getInt("running_time"))
          .withAgeRating(new AgeRating(rs.getString("name"), rs.getString("description")))
          .withBasePriceEur(rs.getDouble("base_price_eur"))
          .withPosterPic(rs.getString("poster_pic"))
          .withTrailer(rs.getString("trailer"))
          .build();
      }

      LOGGER.info("Movie with ID %d successfully retrieved", id);
    } finally {
      if (rs != null) {
        rs.close();
      }

      if (pstmt != null) {
        pstmt.close();
      }
    }

    this.outputParam = movie;
  }
}
