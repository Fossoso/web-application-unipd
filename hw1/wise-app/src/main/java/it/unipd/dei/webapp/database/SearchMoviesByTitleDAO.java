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
 * Searches movies by their title (or part of it).
 */
public final class SearchMoviesByTitleDAO extends AbstractDAO<List<Movie>> {

    /**
     * The SQL statement(s) to be executed.
     * Using ILIKE for case-insensitive partial matching.
     */
    private static final String STATEMENT = "SELECT *, AgeRating.name AS rating_name, AgeRating.description AS rating_description " +
            "FROM Movie INNER JOIN AgeRating ON Movie.rating = AgeRating.rating_id " +
            "WHERE Movie.title ILIKE ? ORDER BY Movie.title ASC";

    private static final String STATEMENT_GENRES = "SELECT Genre.name FROM Genre INNER JOIN HasGenre ON Genre.genre_id = HasGenre.genre_id WHERE HasGenre.movie_id = ?";
    private static final String STATEMENT_AUDIOS = "SELECT Language.name FROM Language INNER JOIN Audio ON Language.lang_id = Audio.lang WHERE Audio.movie_id = ?";
    private static final String STATEMENT_SUBTITLES = "SELECT Language.name FROM Language INNER JOIN Subtitle ON Language.lang_id = Subtitle.lang WHERE Subtitle.movie_id = ?";
    private static final String STATEMENT_CREDITS = "SELECT Worker.worker_id AS worker_id, Worker.name AS worker_name, Worker.surname AS worker_surname, MovieRole.name AS role FROM Worker INNER JOIN Credit ON Worker.worker_id = Credit.worker_id INNER JOIN MovieRole ON Credit.role_id = MovieRole.role_id WHERE Credit.movie_id = ?";

    /**
     * The title string to search for.
     */
    private final String title;

    /**
     * Creates a new object to search for movies by title.
     * * @param con the database connection.
     * @param title the title (or keyword) of the movie.
     */
    public SearchMoviesByTitleDAO(final Connection con, final String title) {
        super(con);
        this.title = title;
    }

    @Override
    protected final void doAccess() throws SQLException {
        List<Movie> movies = new ArrayList<>();

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            // We wrap the title with % for the SQL LIKE operator
            pstmt.setString(1, "%" + title + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Movie movie = Movie.builder()
                            .withId(rs.getLong("movie_id"))
                            .withTitle(rs.getString("title"))
                            .withSynopsis(rs.getString("synopsis"))
                            .withReleaseYear(rs.getInt("release_year"))
                            .withRunningTime(rs.getInt("running_time"))
                            .withAgeRating(new AgeRating(rs.getString("rating_name"), rs.getString("rating_description")))
                            .withBasePriceEur(rs.getDouble("base_price_eur"))
                            .withPosterPic(rs.getString("poster_pic"))
                            .withTrailer(rs.getString("trailer"))
                            .build();

                    // Fetch associated lists for each found movie using its specific ID
                    long currentId = movie.getId();
                    getGenres(movie, currentId);
                    getAudios(movie, currentId);
                    getSubtitles(movie, currentId);
                    getCredits(movie, currentId);

                    movies.add(movie);
                }
            }
        }

        LOGGER.info("Successfully retrieved %d movies matching the title: %s", movies.size(), title);
        this.outputParam = movies;
    }

    /**
     * Retrieves the genres associated with a specific movie ID.
     */
    private final void getGenres(Movie movie, long movieId) throws SQLException {
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT_GENRES)) {
            pstmt.setLong(1, movieId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while(rs.next()) {
                    movie.getGenres().add(new Genre(rs.getString("name")));
                }
            }
        }
    }

    /**
     * Retrieves the audio languages associated with a specific movie ID.
     */
    private final void getAudios(Movie movie, long movieId) throws SQLException {
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT_AUDIOS)) {
            pstmt.setLong(1, movieId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while(rs.next()) {
                    movie.getAudios().add(new Language(rs.getString("name")));
                }
            }
        }
    }

    /**
     * Retrieves the subtitle languages associated with a specific movie ID.
     */
    private final void getSubtitles(Movie movie, long movieId) throws SQLException {
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT_SUBTITLES)) {
            pstmt.setLong(1, movieId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while(rs.next()) {
                    movie.getSubtitles().add(new Language(rs.getString("name")));
                }
            }
        }
    }

    /**
     * Retrieves the credits associated with a specific movie ID.
     */
    private final void getCredits(Movie movie, long movieId) throws SQLException {
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT_CREDITS)) {
            pstmt.setLong(1, movieId);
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