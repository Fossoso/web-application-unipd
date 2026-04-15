package it.unipd.dei.webapp.database;

import it.unipd.dei.webapp.resource.Genre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lists all the genres available in the database.
 */
public class GetMovieGenresStatusDAO extends AbstractDAO<List<Genre>> {

    /**
     * The SQL statement to be executed to retrieve all genres with status, ordered alphabetically by status and name.
     */
    private static final String STATEMENT =
        "SELECT g.*, " +
        "(hg.movie_id IS NOT NULL) AS is_selected " +
        "FROM Genre AS g " +
        "LEFT JOIN HasGenre AS hg ON g.genre_id = hg.genre_id " +
        "AND hg.movie_id = ? " +
        "ORDER BY is_selected DESC, g.name ASC";

    /**
     * The unique identifier of the movie.
     */
    private final int movieId;

    /**
     * Creates a new object for listing all genres with status.
     *
     * @param con the connection to the database.
     * @param movieId the unique identifier of the movie.
     */
    public GetMovieGenresStatusDAO(final Connection con, final int movieId) {
        super(con);
        this.movieId = movieId;
    }

    @Override
    protected final void doAccess() throws SQLException {

        // List to store the retrieved genres
        List<Genre> genres = new ArrayList<>();

        // Use try-with-resources to ensure the PreparedStatement and ResultSet are properly closed
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setInt(1, movieId);

            try (ResultSet rs = pstmt.executeQuery()) {
                // Iterate through the result set and create a new Genre object for each row
                while (rs.next()) {
                    genres.add(new Genre(
                        rs.getInt("genre_id"),
                        rs.getString("name"),
                        rs.getBoolean("is_selected")
                    ));
                }

                // Log the success of the operation
                LOGGER.info("%d genres have been successfully retrieved.", genres.size());
            }
        }

        // Set the output parameter to be returned by the DAO
        this.outputParam = genres;
    }
}