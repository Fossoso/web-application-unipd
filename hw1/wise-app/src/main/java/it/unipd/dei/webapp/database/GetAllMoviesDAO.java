package it.unipd.dei.webapp.database;

import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lists all the active movies available in the database.
 */
public class GetAllMoviesDAO extends AbstractDAO<List<Movie>> {

  /**
   * The SQL statement to be executed to retrieve all active movies, ordered alphabetically by title.
   */
  private static final String STATEMENT =
          "SELECT movie_id, title, synopsis, release_year, running_time, rating, base_price_eur, poster_pic, trailer, is_active " +
                  "FROM Movie ORDER BY title";

  /**
   * Creates a new object for listing all movies.
   *
   * @param con the connection to the database.
   */
  public GetAllMoviesDAO(final Connection con) {
    super(con);
  }

  @Override
  protected final void doAccess() throws SQLException {
    List<Movie> movies = new ArrayList<>();

    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT);
         ResultSet rs = pstmt.executeQuery()) {

      while (rs.next()) {
        movies.add(Movie.builder()
                .withId(rs.getInt("movie_id"))
                .withTitle(rs.getString("title"))
                .withSynopsis(rs.getString("synopsis"))
                .withReleaseYear(rs.getInt("release_year"))
                .withRunningTime(rs.getInt("running_time"))
                .withAgeRating(new AgeRating(rs.getInt("rating"), null, null, 0))
                .withBasePriceEur(rs.getDouble("base_price_eur"))
                .withPosterPic(rs.getString("poster_pic"))
                .withTrailer(rs.getString("trailer"))
                .withIsActive(rs.getBoolean("is_active"))
                .build());
      }

      LOGGER.info("%d movies have been successfully retrieved.", movies.size());
    }

    this.outputParam = movies;
  }
}