package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.Credit;
import it.unipd.dei.webapp.resource.Genre;
import it.unipd.dei.webapp.resource.Language;
import it.unipd.dei.webapp.resource.Movie;
import it.unipd.dei.webapp.resource.MovieRole;
import it.unipd.dei.webapp.resource.Worker;

/**
 * Search a movie by its unique identifier.
 */
public final class SearchMovieByIdDAO extends AbstractDAO<Movie> {
  /**
   * The SQL statement(s) to be executed
   */
  private static final String STATEMENT = "SELECT *, AgeRating.name AS rating_name, AgeRating.description AS rating_description FROM Movie INNER JOIN AgeRating ON Movie.rating = AgeRating.rating_id WHERE Movie.movie_id = ?";
  private static final String STATEMENT_GENRES = "SELECT Genre.name FROM Genre INNER JOIN HasGenre ON Genre.genre_id = HasGenre.genre_id WHERE HasGenre.movie_id = ?";
  private static final String STATEMENT_AUDIOS = "SELECT Language.name FROM Language INNER JOIN Audio ON Language.lang_id = Audio.lang WHERE Audio.movie_id = ?";
  private static final String STATEMENT_SUBTITLES = "SELECT Language.name FROM Language INNER JOIN Subtitle ON Language.lang_id = Subtitle.lang WHERE Subtitle.movie_id = ?";
  private static final String STATEMENT_CREDITS = "SELECT Worker.worker_id AS worker_id, Worker.name AS worker_name, Worker.surname AS worker_surname, MovieRole.name AS role FROM Worker INNER JOIN Credit ON Worker.worker_id = Credit.worker_id INNER JOIN MovieRole ON Credit.role_id = MovieRole.role_id WHERE Credit.movie_id = ?";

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
    Movie movie = null;

    // try-with-resources
    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
      pstmt.setLong(1, id);

      // try-with-resources
      try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) {
          // add general info
          movie = Movie.builder()
            .withId(rs.getLong("movie_id"))
            .withTitle(rs.getString("title"))
            .withSynopsis(rs.getString("synopsis"))
            .withReleaseYear(rs.getInt("release_year"))
            .withRunningTime(rs.getInt("running_time"))
            .withAgeRating(new AgeRating(rs.getString("rating_name"), rs.getString("description")))
            .withBasePriceEur(rs.getDouble("base_price_eur"))
            .withPosterPic(rs.getString("poster_pic"))
            .withTrailer(rs.getString("trailer"))
            .build();

            // fill the lists
            getGenres(movie);
            getAudios(movie);
            getSubtitles(movie);
            getCredits(movie);

            LOGGER.info("Movie with ID %d successfully retrieved", id);
        }
      }
    }

    this.outputParam = movie;
  }

  /**
   * Retrieves the genres associated with the movie.
   * 
   * @param movie the movie.
   * @throws SQLException the exception to throw.
   */
  private final void getGenres(Movie movie) throws SQLException {
    // try-with-resources
    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT_GENRES)) {
      pstmt.setLong(1, id);

      // try-with-resources
      try (ResultSet rs = pstmt.executeQuery()) {
        while(rs.next()) {
          movie.getGenres().add(new Genre(rs.getString("name")));
        }
      }
    }
  }

  /**
   * Retrieves the audio languages associated with the movie.
   * 
   * @param movie the movie.
   * @throws SQLException the exception to throw.
   */
  private final void getAudios(Movie movie) throws SQLException {
    // try-with-resources
    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT_AUDIOS)) {
      pstmt.setLong(1, id);

      // try-with-resources
      try (ResultSet rs = pstmt.executeQuery()) {
        while(rs.next()) {
          movie.getAudios().add(new Language(rs.getString("name")));
        }
      }
    }
  }

  /**
   * Retrieves the subtitle languages associated with the movie.
   * 
   * @param movie the movie.
   * @throws SQLException the exception to throw.
   */
  private final void getSubtitles(Movie movie) throws SQLException {
    // try-with-resources
    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT_SUBTITLES)) {
      pstmt.setLong(1, id);

      // try-with-resources
      try (ResultSet rs = pstmt.executeQuery()) {
        while(rs.next()) {
          movie.getSubtitles().add(new Language(rs.getString("name")));
        }
      }
    }
  }

  /**
   * Retrieves the credits associated with the movie.
   * 
   * @param movie the movie.
   * @throws SQLException the exception to throw.
   */
  private final void getCredits(Movie movie) throws SQLException {
    // try-with-resources
    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT_CREDITS)) {
      pstmt.setLong(1, id);

      // try-with-resources
      try (ResultSet rs = pstmt.executeQuery()) {
        while(rs.next()) {
          movie.getCredits().add(new Credit(
            new Worker(rs.getLong("worker_id"), rs.getString("worker_name"), rs.getString("worker_surname")),
            new MovieRole(rs.getString("role"))
          ));
        }
      }
    }
  }
}
