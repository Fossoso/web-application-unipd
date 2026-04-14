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
 * Searches for all movies belonging to a specific category.
 */
public final class SearchMoviesByCategoryIdDAO extends AbstractDAO<List<Movie>> {

    /**
     * The SQL statement to retrieve the movies.
     * Joins Movie with HasCategory to filter by category_id and joins with AgeRating.
     */
    private static final String STATEMENT = 
        "SELECT m.*, " +
        "ar.name AS rating_name, " +
        "ar.description AS rating_description " +
        "ar.description AS rating_age " + 
        "FROM Movie AS m " +
        "INNER JOIN HasCategory AS hc ON m.movie_id = hc.movie_id " +
        "WHERE hc.category_id = ?";

    /**
     * The unique identifier of the category.
     */
    private final Integer categoryId;

    /**
     * Creates a new object to search for movies by category ID.
     * * @param con the database connection.
     * @param categoryId the ID of the category.
     */
    public SearchMoviesByCategoryIdDAO(final Connection con, final Integer categoryId) {
        super(con);
        this.categoryId = categoryId;
    }

    @Override
    protected final void doAccess() throws SQLException {

        final List<Movie> movies = new ArrayList<>();

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {

            pstmt.setInt(1, categoryId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    movies.add(MovieFactory.fromDBRow(rs));
                }
            }

            LOGGER.info("Successfully retrieved {} movies for category with ID {}", movies.size(), categoryId);

        } catch (SQLException e) {
            LOGGER.error("Unable to search movies for category ID {}.", categoryId, e);
            throw e;
        }

        // Sets the output parameter that can be retrieved by getOutputParam()
        this.outputParam = movies;
    }
}