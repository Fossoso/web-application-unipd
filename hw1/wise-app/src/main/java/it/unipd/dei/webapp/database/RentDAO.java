package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;

public final class RentDAO extends AbstractDAO<Integer> {

    // Query to insert the new rent into the database
    private static final String STATEMENT = "INSERT INTO rent (user_id, movie_id, checkout, is_active) VALUES (?, ?, ?, ?)";

    private final int userId;
    private final int movieId;

    public RentDAO(final Connection conn, final int userId, final int movieId) {
        super(conn);
        this.userId = userId;
        this.movieId = movieId;

    }

    @Override
    protected void doAccess() throws Exception {
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, movieId);
            pstmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            pstmt.setBoolean(4, true);

            pstmt.executeUpdate();
            LOGGER.info("Rent inserted for user %d, movie %d.", userId, movieId);
        }
    }
}