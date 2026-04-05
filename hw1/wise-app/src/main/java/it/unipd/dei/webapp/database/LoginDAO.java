package it.unipd.dei.webapp.database;


import it.unipd.dei.webapp.resource.AppUser;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public final class LoginDAO extends AbstractDAO<AppUser> {

    private static final String STATEMENT =
            "SELECT u.*, r.description " +
                    "FROM appuser u " +
                    "JOIN userrole r ON u.role = r.id " +
                    "WHERE u.email = ? AND u.password = ?";

    private final AppUser loginUser;

    public LoginDAO(final Connection con, final AppUser loginUser) {
        super(con);

        if (loginUser == null) {
            LOGGER.error("The login user cannot be null!");
            throw new NullPointerException("The login user cannot be null!");
        }

        this.loginUser = loginUser;
    }

    @Override
    protected final void doAccess() throws SQLException {
        AppUser loggedUser = null;

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setString(1, loginUser.getEmail());
            pstmt.setString(2, loginUser.getPassword());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    loggedUser = AppUser.fromDBRow(rs);
                    loggedUser.resetPassword();
                }
            }

            if (loggedUser != null) {
                LOGGER.info("User %s successfully logged in!", loggedUser.getEmail());
            } else {
                LOGGER.warn("Wrong credentials for user %s.", loginUser.getEmail());
            }

            this.outputParam = loggedUser;
        }
    }
}
