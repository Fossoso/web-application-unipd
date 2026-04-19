package it.unipd.dei.webapp.database.category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.database.AbstractDAO;
import it.unipd.dei.webapp.resource.movie.Category;

/**
 * Searches for a category in the database using its unique identifier.
 * * <p>If the category is found, a {@link Category} object is created and stored as the output parameter.
 * * If no category matches the provided ID, the output parameter is set to {@code null}.</p>
 */
public final class SearchCategoryByIdDAO extends AbstractDAO<Category> {

    /**
     * The SQL statement to retrieve the category information.
     */
    private static final String STATEMENT = "SELECT * FROM Category WHERE category_id = ?";

    /**
     * The unique identifier of the category.
     */
    private final Integer categoryId;

    /**
     * Creates a new object to search for a category's info.
     *
     * @param con        the database connection.
     * @param categoryId the ID of the category.
     */
    public SearchCategoryByIdDAO(final Connection con, final Integer categoryId) {
        super(con);
        this.categoryId = categoryId;
    }

    /**
     * Accesses the database to find the category details.
     * * @throws SQLException if an error occurs while accessing the database.
     */
    @Override
    protected final void doAccess() throws SQLException {
        Category category = null; // Result of the search

        // try-with-resources
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setInt(1, categoryId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    category = new Category(
                            rs.getInt("category_id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getBoolean("is_active")
                    );

                    LOGGER.info("Category with ID {} successfully found.", categoryId);
                } else {
                    LOGGER.warn("Category with ID {} not found in the database.", categoryId);
                }
            }
        } catch (SQLException e) {
            LOGGER.error("Unable to search for category ID {}.", categoryId, e);
            throw e;
        }

        this.outputParam = category;
    }
}