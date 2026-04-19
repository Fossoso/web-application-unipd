package it.unipd.dei.webapp.database.worker;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.database.AbstractDAO;
import it.unipd.dei.webapp.resource.movie.Worker;


/**
 * Searches for a worker in the database using their unique identifier.
 * * <p>If the worker is found, a {@link Worker} object is created and stored as the output parameter.
 * If no worker matches the provided ID, the output parameter is set to {@code null}.</p>
 */
public final class SearchWorkerByIdDAO extends AbstractDAO<Worker> {

    /**
     * The SQL statement to retrieve the worker's personal information.
     */
    private static final String STATEMENT =
            "SELECT worker_id, name, surname FROM Worker WHERE worker_id = ?";

    /**
     * The unique identifier of the worker.
     */
    private final Integer id;

    /**
     * Creates a new object to search for a worker's info.
     *
     * @param con the database connection.
     * @param id  the ID of the worker.
     */
    public SearchWorkerByIdDAO(final Connection con, final Integer id) {
        super(con);
        this.id = id;
    }

    /**
     * Accesses the database to find the worker details.
     * * @throws SQLException if an error occurs while accessing the database.
     */
    @Override
    protected final void doAccess() throws SQLException {
        Worker worker = null; // Result of the search

        // try-with-resources
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    worker = new Worker(
                            rs.getInt("worker_id"),
                            rs.getString("name"),
                            rs.getString("surname")
                    );

                    LOGGER.info("Worker with ID {} successfully found.", worker.getId());
                } else {
                    LOGGER.warn("Worker with ID {} not found in the database.", id);
                }
            }
        }
        this.outputParam = worker;
    }
}