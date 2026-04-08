package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;


public class ChangeUserRoleDAO extends AbstractDAO<Integer> {

    private static final String STATEMENT =
            "UPDATE appuser SET role = ?, last_update = CURRENT_TIMESTAMP WHERE id = ?";

    private final int targetUserId;
    private final int newRoleId;

    public ChangeUserRoleDAO(final Connection con, final int targetUserId, final int newRoleId) {
        super(con);
        this.targetUserId = targetUserId;
        this.newRoleId = newRoleId;
    }

    @Override
    protected void doAccess() throws Exception {
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setInt(1, newRoleId);
            pstmt.setInt(2, targetUserId);

            // Execute update and store the number of affected rows as the output parameter
            this.outputParam = pstmt.executeUpdate();
            LOGGER.info("Role successfully updated for user %d to role %d.", targetUserId, newRoleId);
        }
    }
}