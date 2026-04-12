package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.resource.AgeRating;

/**
 * Updates an existing age rating.
 */
public final class UpdateAgeRatingDAO extends AbstractDAO<AgeRating> {
    /**
     * The SQL statement to be executed.
     */
    private static final String STATEMENT = "UPDATE AgeRating SET name = ?, description = ?, is_restricted = ? WHERE rating_id = ? RETURNING *";

    /**
     * The age rating data to be updated.
     */
    private final AgeRating ageRating;

    /**
     * Creates a new object to update an age rating in the database.
     *
     * @param con    the database connection.
     * @param ageRating the ageRating containing the updated data.
     */
    public UpdateAgeRatingDAO(final Connection con, final AgeRating ageRating) {
        super(con);

        if (ageRating == null) {
            LOGGER.error("The age rating cannot be null.");
            throw new NullPointerException("The age rating cannot be null.");
        }

        this.ageRating = ageRating;
    }

    @Override
    protected void doAccess() throws SQLException {
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            int i = 1;
            pstmt.setString(i++, ageRating.getName());
            pstmt.setString(i++, ageRating.getDescription());
            pstmt.setBoolean(i++, ageRating.isRestricted());
            pstmt.setInt(i++, ageRating.getId());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    this.outputParam = new AgeRating(
                        rs.getInt("rating_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getBoolean("is_restricted")
                    );

                    LOGGER.info("Age Rating %s (ID: %d) successfully updated.",
                        this.outputParam.getName(), this.outputParam.getId());
                } else {
                    LOGGER.warn("Age Rating with ID %d not found for update.", ageRating.getId());
                    this.outputParam = null;
                }
            }
        }
    }
}