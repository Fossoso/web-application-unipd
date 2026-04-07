package it.unipd.dei.webapp.database;


import it.unipd.dei.webapp.resource.AppUser;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public final class GetProfileByIDDAO extends AbstractDAO<AppUser> {

    private static final String STATEMENT = "SELECT u.*, r.description " + "FROM appuser u " + "JOIN userrole r ON u.role = r.id " + "WHERE u.id = ?";

    private final Integer ID;

    public GetProfileByIDDAO(final Connection con, final Integer ID) {
        super(con);

        if (ID == null) {
            LOGGER.error("The profile ID cannot be null!");
            throw new NullPointerException("The profile ID cannot be null!");
        }

        this.ID = ID;
    }

    @Override
    protected final void doAccess() throws SQLException {
        AppUser returningUser = null;

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setInt(1, ID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    returningUser = AppUser.fromDBRow(rs);
                    returningUser.resetPassword();
                }
            }

            if (returningUser != null) {
                LOGGER.info("User %s (ID %d) successfully retrieved from the database.", returningUser.getEmail(), ID);
            } else {
                LOGGER.warn("User with ID %d not found in the database.", ID);
            }

            this.outputParam = returningUser;
        }
    }
}
