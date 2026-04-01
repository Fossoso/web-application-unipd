package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.Movie;

/**
 * Searches for all movies belonging to a specific category.
 * Based on the HasCategory relationship.
 */
public final class SearchMoviesByCategoryIdDAO extends AbstractDAO<List<Movie>> {

    /**
     * The SQL statement to be executed.
     * Joins Movie with HasCategory to filter by category_id and joins with AgeRating
     * to populate the full Movie object.
     */
    private static final String STATEMENT =
            "SELECT m.movie_id, m.title, m.synopsis, m.release_year, m.running_time, " +
                    "m.base_price_eur, m.poster_pic, m.trailer, " +
                    "ar.name AS rating_name, ar.description AS rating_description " +
                    "FROM Movie AS m " +
                    "INNER JOIN HasCategory AS hc ON m.movie_id = hc.movie_id " +
                    "INNER JOIN AgeRating AS ar ON m.rating = ar.rating_id " + // m.rating matches schema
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

        PreparedStatement pstmt = null;
        ResultSet rs = null;

        // results of the search
        final List<Movie> movies = new ArrayList<>();

        try {
            pstmt = con.prepareStatement(STATEMENT);
            pstmt.setInt(1, categoryId);

            rs = pstmt.executeQuery();

            while (rs.next()) {
                // Build the movie object using the provided builder pattern
                Movie movie = Movie.builder()
                        .withId(rs.getLong("movie_id"))
                        .withTitle(rs.getString("title"))
                        .withSynopsis(rs.getString("synopsis"))
                        .withReleaseYear(rs.getInt("release_year"))
                        .withRunningTime(rs.getInt("running_time"))
                        .withAgeRating(new AgeRating(
                                rs.getString("rating_name"),
                                rs.getString("rating_description")
                        ))
                        .withBasePriceEur(rs.getDouble("base_price_eur"))
                        .withPosterPic(rs.getString("poster_pic"))
                        .withTrailer(rs.getString("trailer"))
                        .build();

                movies.add(movie);
            }

            LOGGER.info("Successfully retrieved %d movies for category with ID %d", movies.size(), categoryId);

        } finally {
            if (rs != null) {
                rs.close();
            }

            if (pstmt != null) {
                pstmt.close();
            }
        }

        // Sets the output parameter to be retrieved by the caller
        this.outputParam = movies;
    }
}