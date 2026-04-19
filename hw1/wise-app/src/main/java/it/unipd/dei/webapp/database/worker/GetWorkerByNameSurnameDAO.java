package it.unipd.dei.webapp.database.worker;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.database.AbstractDAO;
import it.unipd.dei.webapp.resource.movie.Worker;

/**
 * Checks for the existence of a worker in the database by name and surname.
 */
public final class GetWorkerByNameSurnameDAO extends AbstractDAO<Worker> {

    /**
     * The SQL statement to find a worker by their full name.
     */
    private static final String STATEMENT = "SELECT worker_id, name, surname FROM Worker WHERE name = ? AND surname = ?";

    /**
     * The name of the worker to search for.
     */
    private final String name;

    /**
     * The surname of the worker to search for.
     */
    private final String surname;

    /**
     * Creates a new object to search for a worker.
     *
     * @param con     the database connection.
     * @param name    the first name of the worker.
     * @param surname the last name of the worker.
     */
    public GetWorkerByNameSurnameDAO(final Connection con, final String name, final String surname) {
        super(con);
        this.name = name;
        this.surname = surname;
    }

    @Override
    protected void doAccess() throws SQLException {
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setString(1, name);
            pstmt.setString(2, surname);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Worker found, populate the output parameter
                    this.outputParam = new Worker(
                            rs.getInt("worker_id"),
                            rs.getString("name"),
                            rs.getString("surname")
                    );
                } else {
                    // No worker found with this name/surname combination
                    this.outputParam = null;
                }
            }
        }
    }
}