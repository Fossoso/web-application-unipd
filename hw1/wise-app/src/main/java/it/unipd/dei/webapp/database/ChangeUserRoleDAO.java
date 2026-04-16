package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;

/**
 * DAO responsible for updating a user's role in the system.
 */
public class ChangeUserRoleDAO extends AbstractDAO<Integer> {

    /**
     * The SQL statement used to update the user's role.
     */
    private static final String STATEMENT =
            "UPDATE appuser SET role = ?, last_update = CURRENT_TIMESTAMP WHERE id = ?";

    /**
     * The unique identifier of the user whose role is being changed.
     */
    private final int targetUserId;

    /**
     * The ID of the new role being assigned to the user (e.g., 0 for Standard,
     * 1 for Staff, 2 for Admin).
     */
    private final int newRoleId;

    /**
     * @param con          the connection to the database.
     * @param targetUserId the ID of the user to be updated.
     * @param newRoleId    the ID of the new role to assign.
     */
    public ChangeUserRoleDAO(final Connection con, final int targetUserId, final int newRoleId) {
        super(con);
        this.targetUserId = targetUserId;
        this.newRoleId = newRoleId;
    }

    /**
     * Executes the database update operation.
     * * @throws Exception if a database access error occurs or the connection is closed.
     */
    @Override
    protected void doAccess() throws Exception {
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {

            // bind the new role ID to the first '?'
            pstmt.setInt(1, newRoleId);

            // bind the target user ID to the second '?'
            pstmt.setInt(2, targetUserId);

            // execute the UPDATE query. executeUpdate() returns the number of affected rows.
            this.outputParam = pstmt.executeUpdate();

            LOGGER.info("Role successfully updated for user %d to role %d.", targetUserId, newRoleId);
        }
    }
}