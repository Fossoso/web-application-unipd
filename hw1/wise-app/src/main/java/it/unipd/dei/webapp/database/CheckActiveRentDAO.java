package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;

public final class CheckActiveRentDAO extends AbstractDAO<Timestamp> {

    // Retrieves the expiration date if the rent is active and hasn't expired yet
    private static final String STATEMENT =
            "SELECT re.expiration " +
                    "FROM rent r " +
                    "JOIN rent_expiration re ON r.id = re.rent " +
                    "WHERE r.user_id = ? AND r.movie_id = ? AND r.is_active = true AND re.expiration > ? " +
                    "ORDER BY re.expiration DESC LIMIT 1";

    private final int userId;
    private final int movieId;

    public CheckActiveRentDAO(final Connection conn, final int userId, final int movieId) {
        super(conn);
        this.userId = userId;
        this.movieId = movieId;
    }

    @Override
    protected void doAccess() throws Exception {
        Timestamp now = new Timestamp(System.currentTimeMillis());

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, movieId);
            pstmt.setTimestamp(3, now);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    this.outputParam = rs.getTimestamp("expiration");
                } else {
                    this.outputParam = null; // No active rent found
                }
            }
        }

        if (this.outputParam != null) {
            LOGGER.info("Active rent found for user %d, movie %d. Expires at: %s", userId, movieId, this.outputParam.toString());
        }
    }
}