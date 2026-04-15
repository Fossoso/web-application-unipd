package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
  private static final String STATEMENT = "SELECT *, AgeRating.name AS rating_name, AgeRating.description AS rating_description, AgeRating.age AS rating_age FROM Movie INNER JOIN AgeRating ON Movie.rating = AgeRating.rating_id WHERE Movie.movie_id = ?";
  private static final String STATEMENT_GENRES = "SELECT Genre.name FROM Genre INNER JOIN HasGenre ON Genre.genre_id = HasGenre.genre_id WHERE HasGenre.movie_id = ?";
  private static final String STATEMENT_AUDIOS = "SELECT Language.name FROM Language INNER JOIN Audio ON Language.lang_id = Audio.lang WHERE Audio.movie_id = ?";
  private static final String STATEMENT_SUBTITLES = "SELECT Language.name FROM Language INNER JOIN Subtitle ON Language.lang_id = Subtitle.lang WHERE Subtitle.movie_id = ?";
  private static final String STATEMENT_CREDITS = "SELECT Worker.worker_id AS worker_id, Worker.name AS worker_name, Worker.surname AS worker_surname, MovieRole.name AS role FROM Worker INNER JOIN Credit ON Worker.worker_id = Credit.worker_id INNER JOIN MovieRole ON Credit.role_id = MovieRole.role_id WHERE Credit.movie_id = ?";

  /**
   * The unique identifier of the movie
   */
  private final Integer id;

  /**
   * Creates a new object to search for a movie by ID.
   * 
   * @param con the database connection.
   * @param id the id of the movie.
   */
  public SearchMovieByIdDAO(final Connection con, final Integer id) {
    super(con);
    this.id = id;
  }

  @Override
  protected final void doAccess() throws SQLException {
    Movie movie = null;

    // try-with-resources
    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
      pstmt.setInt(1, id);

      // try-with-resources
      try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) {
          movie = Movie.builder()
            .withId(rs.getInt("movie_id"))
            .withTitle(rs.getString("title"))
            .withSynopsis(rs.getString("synopsis"))
            .withReleaseYear(rs.getInt("release_year"))
            .withRunningTime(rs.getInt("running_time"))
            .withAgeRating(new AgeRating(
              rs.getInt("rating"),
              rs.getString("rating_name"), 
              rs.getString("description"),
              rs.getInt("rating_age")
              ))
            .withBasePriceEur(rs.getDouble("base_price_eur"))
            .withPosterPic(rs.getString("poster_pic"))
            .withTrailer(rs.getString("trailer"))
            .withGenres(getGenres())
            .withAudios(getAudios())
            .withSubtitles(getSubtitles())
            .withCredits(getCredits())
            .withIsActive(rs.getBoolean("is_active"))
            .build();

            LOGGER.info("Movie with ID %d successfully retrieved", id);
        }
      }
    }

    this.outputParam = movie;
  }

  /**
   * Retrieves the genres associated with the movie.
   * 
   * @return the list of genres.
   * @throws SQLException the exception to throw.
   */
  private final List<Genre> getGenres() throws SQLException {
    List<Genre> genres = new ArrayList<>();
    // try-with-resources
    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT_GENRES)) {
      pstmt.setInt(1, id);

      // try-with-resources
      try (ResultSet rs = pstmt.executeQuery()) {
        while(rs.next()) {
          genres.add(new Genre(rs.getString("name")));
        }
      }
    }

    return genres;
  }

  /**
   * Retrieves the audio languages associated with the movie.
   * 
   * @return the list of audio languages.
   * @throws SQLException the exception to throw.
   */
  private final List<Language> getAudios() throws SQLException {
    List<Language> audios = new ArrayList<>();

    // try-with-resources
    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT_AUDIOS)) {
      pstmt.setInt(1, id);

      // try-with-resources
      try (ResultSet rs = pstmt.executeQuery()) {
        while(rs.next()) {
          audios.add(new Language(rs.getString("name")));
        }
      }
    }

    return audios;
  }

  /**
   * Retrieves the subtitle languages associated with the movie.
   * 
   * @return the list of subtitle languages.
   * @throws SQLException the exception to throw.
   */
  private final List<Language> getSubtitles() throws SQLException {
    List<Language> subtitles = new ArrayList<>();

    // try-with-resources
    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT_SUBTITLES)) {
      pstmt.setInt(1, id);

      // try-with-resources
      try (ResultSet rs = pstmt.executeQuery()) {
        while(rs.next()) {
          subtitles.add(new Language(rs.getString("name")));
        }
      }
    }

    return subtitles;
  }

  /**
   * Retrieves the credits associated with the movie.
   * 
   * @return the list of credits.
   * @throws SQLException the exception to throw.
   */
  private final List<Credit> getCredits() throws SQLException {
    List<Credit> credits = new ArrayList<>();

    // try-with-resources
    try (PreparedStatement pstmt = con.prepareStatement(STATEMENT_CREDITS)) {
      pstmt.setInt(1, id);

      // try-with-resources
      try (ResultSet rs = pstmt.executeQuery()) {
        while(rs.next()) {
          credits.add(new Credit(
            new Worker(rs.getInt("worker_id"), rs.getString("worker_name"), rs.getString("worker_surname")),
            new MovieRole(rs.getString("role"))
          ));
        }
      }
    }

    return credits;
  }
}
