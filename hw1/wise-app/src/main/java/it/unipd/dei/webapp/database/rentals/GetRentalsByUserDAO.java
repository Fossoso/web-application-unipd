package it.unipd.dei.webapp.database.rentals;

import it.unipd.dei.webapp.database.AbstractDAO;
import it.unipd.dei.webapp.resource.rentals.Rental;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public final class GetRentalsByUserDAO extends AbstractDAO<List<Rental>> {

    private static final String STATEMENT =
            "SELECT r.id, r.movie_id, m.title, r.checkout, r.is_active, re.expiration " +
                    "FROM rent r " +
                    "JOIN movie m ON r.movie_id = m.movie_id " +
                    "LEFT JOIN rent_expiration re ON re.rent = r.id " +
                    "WHERE r.user_id = ? " +
                    "ORDER BY r.checkout DESC";

    private final int userId;

    public GetRentalsByUserDAO(final Connection conn, final int userId) {
        super(conn);
        this.userId = userId;
    }

    @Override
    protected void doAccess() throws Exception {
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
                            rs.getBoolean("is_active"),
                            rs.getTimestamp("expiration")
                    ));
                }
            }
        }

        LOGGER.info("Loaded %d rents for user %d.", rentals.size(), userId);
        this.outputParam = rentals;
    }
}