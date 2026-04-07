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
     * The SQL statement to retrieve the category information.
     */
    private static final String STATEMENT_CATEGORY =
            "SELECT name, description FROM Category WHERE category_id = ?";

    /**
     * The SQL statement to retrieve the movies.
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
     * The retrieved name of the category.
     */
    private String categoryName;

    /**
     * The retrieved description of the category.
     */
    private String categoryDescription;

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

        PreparedStatement pstmtCategory = null;
        ResultSet rsCategory = null;

        PreparedStatement pstmtMovies = null;
        ResultSet rsMovies = null;

        // results of the search
        final List<Movie> movies = new ArrayList<>();

        try {
            // Fetch the Category's Name and Description
            pstmtCategory = con.prepareStatement(STATEMENT_CATEGORY);
            pstmtCategory.setInt(1, categoryId);
            rsCategory = pstmtCategory.executeQuery();

            if (rsCategory.next()) {
                this.categoryName = rsCategory.getString("name");
                this.categoryDescription = rsCategory.getString("description");
            } else {
                LOGGER.warn("Category with ID {} not found in the database.", categoryId);
                // If no category is found, fields remain null
            }

            // Fetch the Movies
            pstmtMovies = con.prepareStatement(STATEMENT);
            pstmtMovies.setInt(1, categoryId);

            rsMovies = pstmtMovies.executeQuery();

            while (rsMovies.next()) {
                // Build the movie object using the provided builder pattern
                Movie movie = Movie.builder()
                        .withId(rsMovies.getInt("movie_id"))
                        .withTitle(rsMovies.getString("title"))
                        .withSynopsis(rsMovies.getString("synopsis"))
                        .withReleaseYear(rsMovies.getInt("release_year"))
                        .withRunningTime(rsMovies.getInt("running_time"))
                        .withAgeRating(new AgeRating(
                                rsMovies.getString("rating_name"),
                                rsMovies.getString("rating_description")
                        ))
                        .withBasePriceEur(rsMovies.getDouble("base_price_eur"))
                        .withPosterPic(rsMovies.getString("poster_pic"))
                        .withTrailer(rsMovies.getString("trailer"))
                        .build();

                movies.add(movie);
            }

            LOGGER.info("Successfully retrieved %d movies for category with ID %d", movies.size(), categoryId);

        } finally {
            // Safely close all database resources in reverse order
            if (rsCategory != null) {
                rsCategory.close();
            }
            if (pstmtCategory != null) {
                pstmtCategory.close();
            }
            if (rsMovies != null) {
                rsMovies.close();
            }
            if (pstmtMovies != null) {
                pstmtMovies.close();
            }
        }

        // Sets the output parameter to be retrieved by the caller
        this.outputParam = movies;
    }

    /**
     * Gets the name of the retrieved category.
     * * @return the category's name, or null if the category was not found.
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * Gets the name of the retrieved category.
     * * @return the category's description, or null if the category was not found.
     */
    public String getCategoryDescription() {
        return categoryDescription;
    }

}