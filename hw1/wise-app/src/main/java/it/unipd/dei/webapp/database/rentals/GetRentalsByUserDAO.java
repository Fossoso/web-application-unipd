package it.unipd.dei.webapp.database.rentals;

import it.unipd.dei.webapp.database.AbstractDAO;
import it.unipd.dei.webapp.resource.rentals.Rental;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * Gets all the rentals for a specific user.
 */
public final class GetRentalsByUserDAO extends AbstractDAO<List<Rental>> {

    /**
     * The SQL statement to be executed.
     */
    private static final String STATEMENT =
            "SELECT r.id, r.movie_id, m.title, r.checkout, t.amount, re.expiration " +
                    "FROM rent r " +
                    "JOIN movie m ON r.movie_id = m.movie_id " +
                    "LEFT JOIN rent_expiration re ON re.rent = r.id " +
                    "LEFT JOIN transactions t ON r.id = t.rent "+
                    "WHERE r.user_id = ? " +
                    "ORDER BY r.checkout DESC";

    /**
     * The ID of the user whose rentals are being retrieved.
     */
    private final int userId;

    /**
     * Creates a new object to get all the rentals for a specific user.
     *
     * @param conn   the database connection.
     * @param userId the ID of the user.
     */
    public GetRentalsByUserDAO(final Connection conn, final int userId) {
        super(conn);
        this.userId = userId;
    }

    /**
     * Gets all the rentals for a specific user from the database.
     *
     * @throws Exception if an error occurs while accessing the database.
     */
    @Override
    protected final void doAccess() throws Exception {
        List<Rental> rentals = new ArrayList<>();

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rentals.add(new Rental(
                            rs.getInt("id"),
                            rs.getInt("movie_id"),
                            rs.getString("title"),
                            rs.getTimestamp("checkout"),
                            rs.getDouble("amount"),
                            rs.getTimestamp("expiration")
                    ));
                }
            }
        }

        LOGGER.info("Loaded %d rents for user %d.", rentals.size(), userId);
        outputParam = rentals;
    }
}