package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class VerifyMagiclinkDao extends AbstractDAO<Boolean> {
    private static final String STATEMENT = "SELECT * FROM magiclinks WHERE token = ?";

    private final String token;

    public VerifyMagiclinkDao(final Connection con, String token) {
        super(con);

        if (token == null) {
            LOGGER.error("The new user cannot be null!");
            throw new NullPointerException("The new user cannot be null!");
        }

        this.token = token;
    }

    @Override
    protected void doAccess() throws Exception {
        boolean found = false;

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setString(1, token);
            pstmt.executeQuery();
            if (pstmt.getResultSet().next()) {
                found = true;
            }

            this.outputParam = found;
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
//                LOGGER.warn("An account with email %s is already registered.", newUser.getEmail());
//                this.duplicateEmail = true;
                this.outputParam = null;
            } else {
                throw e;
            }
        }
    }
}
