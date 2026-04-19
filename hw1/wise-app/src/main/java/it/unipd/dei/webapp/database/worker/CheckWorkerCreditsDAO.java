package it.unipd.dei.webapp.database.worker;

import it.unipd.dei.webapp.database.AbstractDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Checks if a worker is referenced in the Credit table (i.e., assigned to a movie).
 * <p>
 * This is used to prevent the deletion of workers who are actively linked
 * to existing movies, which would violate foreign key constraints.
 * </p>
 */
public final class CheckWorkerCreditsDAO extends AbstractDAO<Boolean> {

    /**
     * The SQL statement to count the number of credits associated with a worker.
     */
    private static final String STATEMENT = "SELECT COUNT(*) AS credit_count FROM Credit WHERE worker_id = ?";

    /**
     * The ID of the worker to check.
     */
    private final int workerId;

    /**
     * Creates a new object to check a worker's credit references.
     *
     * @param con      the database connection.
     * @param workerId the ID of the worker.
     */
    public CheckWorkerCreditsDAO(final Connection con, final int workerId) {
        super(con);
        this.workerId = workerId;
    }

    @Override
    protected void doAccess() throws SQLException {
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setInt(1, workerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt("credit_count");
                    // If count > 0, the worker has credits and cannot be safely deleted
                    this.outputParam = count > 0;
                } else {
                    this.outputParam = false;
                }
            }
        }
    }
}