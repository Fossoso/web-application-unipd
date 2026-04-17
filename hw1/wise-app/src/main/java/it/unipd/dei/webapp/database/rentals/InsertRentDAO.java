package it.unipd.dei.webapp.database.rentals;

import it.unipd.dei.webapp.database.AbstractDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;

public final class InsertRentDAO extends AbstractDAO<Integer> {

    // Query to insert the new rent into the database
    private static final String STATEMENT =
            "INSERT INTO rent (user_id, movie_id, checkout, is_active) VALUES (?, ?, ?, ?) RETURNING id";

    private final int userId;
    private final int movieId;

    public InsertRentDAO(final Connection conn, final int userId, final int movieId) {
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
            pstmt.setBoolean(4, true);

            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                this.outputParam = rs.getInt("id");
            }
        }

        LOGGER.info("Rent inserted with id %d for user %d, movie %d.", this.outputParam, userId, movieId);
    }
}