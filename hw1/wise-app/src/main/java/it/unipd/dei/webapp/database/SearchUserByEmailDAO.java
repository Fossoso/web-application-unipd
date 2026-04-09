package it.unipd.dei.webapp.database;

import it.unipd.dei.webapp.resource.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * xxx
 */
public final class SearchUserByEmailDAO extends AbstractDAO<AppUser> {
    /**
     * The SQL statement(s) to be executed
     */
    private static final String STATEMENT = "SELECT u.*, r.description FROM Appuser u JOIN userrole r ON u.role = r.id WHERE email = ?";

    /**
     * The xxxx
     */
    private final String email;

    /**
     * Creates a new object to search xxxx
     *
     * @param con the database connection.
     */
    public SearchUserByEmailDAO(final Connection con, final String email) {
        super(con);
        if (email == null) {
            LOGGER.error("The login user cannot be null!");
            throw new NullPointerException("The login user cannot be null!");
        }

        this.email = email;
    }

    @Override
    protected final void doAccess() throws SQLException {
        AppUser retrievedUser = null;

        // try-with-resources
        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setString(1, email);

            // try-with-resources
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    retrievedUser = AppUser.fromDBRow(rs);
                    retrievedUser.resetPassword();
                    LOGGER.info("User with email %s successfully retrieved", email);
                }
            }
        }

        this.outputParam = retrievedUser;
    }
}
